package bankprojekt.aktienhandel;
import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Konto;
import bankprojekt.basisdaten.Kunde;
import bankprojekt.exceptions.GesperrtException;
import bankprojekt.exceptions.UngueltigeKontonummerException;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import java.io.Serializable;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;


/**
 * Ein Konto mit Aktiendepot.
 */
public class Aktienkonto extends Konto implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<String, Integer> depot = new ConcurrentHashMap<>();
    private transient List<DepotBeobachter> depotBeobachter;

    /**
     * Executor fur die Auftraege
     */
    private transient ScheduledExecutorService auftragsService;

    /**
     * Lock-Objekt
     */
    private transient Object lock;

    public Aktienkonto(Kunde inhaber, long kontonummer) throws UngueltigeKontonummerException {
        super(inhaber, kontonummer);
        this.lock = new Object();
        this.auftragsService = Executors.newScheduledThreadPool(2);
        this.depotBeobachter = new CopyOnWriteArrayList<>();
    }

    public Aktienkonto() {
        super();
        this.lock = new Object();
        this.auftragsService = Executors.newScheduledThreadPool(2);
        this.depotBeobachter = new CopyOnWriteArrayList<>();
    }

    /**
     * Snapshot vom Depot
     */
    public Map<String, Integer> getDepot() {
        return Collections.unmodifiableMap(new HashMap<>(depot));
    }

    /**
     * Wartet asynchron bis der Kurs <= hochstpreis ist und kauft dann.
     */
    public Future<Geldbetrag> kaufauftrag(String wkn, int anzahl, Geldbetrag hoechstpreis) {
    if (wkn == null || hoechstpreis == null){throw new IllegalArgumentException("wkn / hoechstpreis darf nicht null sein");}
    if (anzahl <= 0) {throw new IllegalArgumentException("anzahl muss > 0 sein");}
    if (hoechstpreis.isNegativ()) {throw new IllegalArgumentException("hoechstpreis darf nicht negativ sein");}

    Aktie aktie = Aktie.getAktie(wkn);
    if (aktie == null) {return CompletableFuture.completedFuture(Geldbetrag.NULL_EURO);}

    CompletableFuture<Geldbetrag> ergebnis = new CompletableFuture<>();
    AtomicReference<ScheduledFuture<?>> self = new AtomicReference<>();

    Runnable pruefen = () -> {
        try {
            if (ergebnis.isDone()) {
                ScheduledFuture<?> f = self.get();
                if (f != null) {f.cancel(false);}
                return;
            }

            Geldbetrag kurs = aktie.getKurs();
            if (kurs.compareTo(hoechstpreis) <= 0) {
                Geldbetrag gesamtpreis = kurs.mal(anzahl);

                Map<String, Integer> snapshot = null;

                synchronized (lock) {
                    if (this.isGesperrt()) {
                        ergebnis.complete(Geldbetrag.NULL_EURO);
                    } else if (this.getKontostand().minus(gesamtpreis).isNegativ()) {
                        ergebnis.complete(Geldbetrag.NULL_EURO);
                    } else {
                        this.setKontostand(this.getKontostand().minus(gesamtpreis));
                        depot.merge(wkn, anzahl, Integer::sum);

                        snapshot = getDepot();
                        ergebnis.complete(gesamtpreis);
                    }
                }

                if (snapshot != null) {notifyDepotBeobachter(snapshot);}

                ScheduledFuture<?> f = self.get();
                if (f != null) {f.cancel(false);}
            }
        } catch (RuntimeException e) {
            ergebnis.complete(Geldbetrag.NULL_EURO);
            ScheduledFuture<?> f = self.get();
            if (f != null) {f.cancel(false);}
        }
    };

    ScheduledFuture<?> f = auftragsService.scheduleAtFixedRate(pruefen, 0, 1, TimeUnit.SECONDS);
    self.set(f);

    return ergebnis;
}

    /**
     * Wartet asynchron bis der Kurs >= minimalpreis ist und verkauft dann den kompletten Bestand.
     */
    public Future<Geldbetrag> verkaufauftrag(String wkn, Geldbetrag minimalpreis) {
    if (wkn == null || minimalpreis == null){throw new IllegalArgumentException("wkn / minimalpreis darf nicht null sein");}
    if (minimalpreis.isNegativ()){throw new IllegalArgumentException("minimalpreis darf nicht negativ sein");}
    if (!depot.containsKey(wkn)) {return CompletableFuture.completedFuture(Geldbetrag.NULL_EURO);}

    Aktie aktie = Aktie.getAktie(wkn);
    if (aktie == null) {return CompletableFuture.completedFuture(Geldbetrag.NULL_EURO);}

    CompletableFuture<Geldbetrag> ergebnis = new CompletableFuture<>();
    AtomicReference<ScheduledFuture<?>> self = new AtomicReference<>();

    Runnable pruefen = () -> {
        try {
            if (ergebnis.isDone()) {
                ScheduledFuture<?> f2 = self.get();
                if (f2 != null) {f2.cancel(false);}
                return;
            }

            Integer stueck = depot.get(wkn);
            if (stueck == null || stueck <= 0) {
                ergebnis.complete(Geldbetrag.NULL_EURO);
                ScheduledFuture<?> f2 = self.get();
                if (f2 != null) {f2.cancel(false);}
                return;
            }

            Geldbetrag kurs = aktie.getKurs();
            if (kurs.compareTo(minimalpreis) >= 0) {

                Map<String, Integer> snapshot = null;

                synchronized (lock) {
                    int aktuell = depot.getOrDefault(wkn, 0);
                    if (aktuell <= 0) {
                        ergebnis.complete(Geldbetrag.NULL_EURO);
                    } else {
                        Geldbetrag erloes = kurs.mal(aktuell);
                        this.setKontostand(this.getKontostand().plus(erloes));
                        depot.remove(wkn);

                        snapshot = getDepot();
                        ergebnis.complete(erloes);
                    }
                }

                if (snapshot != null) {notifyDepotBeobachter(snapshot);}

                ScheduledFuture<?> f2 = self.get();
                if (f2 != null) {f2.cancel(false);}
            }
        } catch (RuntimeException e) {
            ergebnis.complete(Geldbetrag.NULL_EURO);
            ScheduledFuture<?> f2 = self.get();
            if (f2 != null) {f2.cancel(false);}
        }
    };

    ScheduledFuture<?> f = auftragsService.scheduleAtFixedRate(pruefen, 0, 1, TimeUnit.SECONDS);
    self.set(f);
    return ergebnis;
}

    /**
     * Damit ein Demo-Programm nicht ewig lauft.
     */
    public void shutdown() {
        if (auftragsService != null) {
            auftragsService.shutdownNow();
        }
    }

    /**
     * Deserialisiert object.
     * @param in the ObjectInputStream
     * @throws IOException I/O Error
     * @throws ClassNotFoundException if Class nicht gefunden
     */
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        this.lock = new Object();
        this.auftragsService = Executors.newScheduledThreadPool(2);
        this.depotBeobachter = new CopyOnWriteArrayList<>();
    }

    @Override
    protected Object getAbhebenLock() {
        if(this.lock == null)
            this.lock = new Object();
        return this.lock;
    }

    /**
     * Fugt einen DepotBeobachter hinzu.
     * @param b der Beobachter
     * @throws IllegalArgumentException wenn b null ist
     */
    public void addDepotBeobachter(DepotBeobachter b) {
        if (b == null) throw new IllegalArgumentException("Beobachter darf nicht null sein");
        if (depotBeobachter == null) depotBeobachter = new CopyOnWriteArrayList<>();
        depotBeobachter.add(b);
    }

    /**
     * Entfernt einen DepotBeobachter.
     * @param b der zu entfernende Beobachter
     */
    public void removeDepotBeobachter(DepotBeobachter b) {
        if (b == null) {return;}
        if (depotBeobachter != null) {depotBeobachter.remove(b);}
    }

    /**
     * Benachrichtigt alle DepotBeobachter, dass das Depot geaendert wurde.
     * @param snapshot ein Snapshot des Depot
     */
    private void notifyDepotBeobachter(Map<String, Integer> snapshot) {
        if (depotBeobachter == null) {return;}
        for (DepotBeobachter b : depotBeobachter) {
            try {
                b.depotWurdeGeaendert(this, snapshot);
            } catch (RuntimeException ignored) {
            }
        }
    }

}
