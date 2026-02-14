package bankprojekt.verwaltung;

import bankprojekt.basisdaten.Kunde;
import bankprojekt.basisdaten.Girokonto;
import bankprojekt.basisdaten.Sparbuch;
import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Konto;
import bankprojekt.exceptions.GesperrtException;

import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.io.*;
import bankprojekt.fabriken.Kontofabrik;

/**
 * Bankverwaltung
 */
public class Bank implements Serializable {
    private static final long serialVersionUID = 1L;

    private final long bankleitzahl;
    private long nextKontonummer = 1L;

    private int nextDauerauftragId = 1;
    private transient ScheduledExecutorService dauerauftragService = Executors.newScheduledThreadPool(1);
    private transient Map<Integer, ScheduledFuture<?>> dauerauftraege = new HashMap<>();

    private long naechsteKontonummer = 1000000000L;

    private long generiereKontonummer() {
        return naechsteKontonummer++;
    }


    /**
     * Sammlung aller Konten
     */
    private final Map<Long, Konto> konten = new HashMap<>();

    /**
     * Erstellt eine Bankverwaltung
     *
     * @param bankleitzahl die Bankleitzahl
     * @throws IllegalArgumentException wenn die Bankleitzahl negativ ist
     */
    public Bank(long bankleitzahl) {
        if (bankleitzahl < 0) {
            throw new IllegalArgumentException("Bankleitzahl darf nicht negativ sein");
        }
        this.bankleitzahl = bankleitzahl;
    }

    /**
     * Liefert die Bankleitzahl
     *
     * @return die Bankleitzahl
     */
    public long getBankleitzahl() {
        return bankleitzahl;
    }

    /**
     * Liefert die nächste Kontonummer
     *
     * @return die nächste Kontonummer
     */
    private long neueKontonummer() {
        while (konten.containsKey(nextKontonummer)) {
            nextKontonummer++;
        }
        return nextKontonummer++;
    }


    /**
     * Liefert zu allen Konten eine Zeile Kontonummer und Kontostand.
     */
    public String getAlleKonten() {
        List<Long> ids = new ArrayList<>(konten.keySet());
        Collections.sort(ids);

        StringBuilder sb = new StringBuilder();
        for (Long id : ids) {
            Konto k = konten.get(id);
            sb.append(id)
                    .append(" ")
                    .append(k.getKontostand())
                    .append("\n");
        }
        return sb.toString();
    }

    /**
     * Liefert eine Liste aller Kontonummern
     *
     * @return die Liste der Kontonummern
     */
    public List<Long> getAlleKontonummern() {
        List<Long> list = new ArrayList<>(konten.keySet());
        Collections.sort(list);
        return list;
    }

    /**
     * Liefert den Kontostand eines Kontos zurück.
     *
     * @param kontonummer die Kontonummer
     * @return der Kontostand
     * @throws IllegalArgumentException wenn das Konto nicht gefunden wird
     */
    public Geldbetrag getKontostand(long kontonummer) {
        Konto k = konten.get(kontonummer);
        if (k == null) throw new IllegalArgumentException("Konto nicht gefunden: " + kontonummer);
        return k.getKontostand();
    }

    /**
     * Einzahlen eines Kontos um einen bestimmten Betrag.
     *
     * @param auf    die Kontonummer
     * @param betrag der Betrag
     * @throws GesperrtException wenn das Konto nicht gefunden wird
     */
    public void geldEinzahlen(long auf, Geldbetrag betrag) throws GesperrtException {
        if (betrag == null) {
            throw new IllegalArgumentException("Betrag darf nicht null sein");
        }
        Konto k = konten.get(auf);
        if (k == null) {
            throw new IllegalArgumentException("Konto nicht gefunden: " + auf);
        }
        k.einzahlen(betrag);
    }

    /**
     * Abheben um einen bestimmten Betrag.
     *
     * @param von    die Kontonummer
     * @param betrag der Betrag
     * @return true, wenn die Abhebung erfolgreich war, false, wenn nicht
     * @throws GesperrtException wenn das Konto nicht gefunden wird
     */
    public boolean geldAbheben(long von, Geldbetrag betrag) throws GesperrtException {
        if (betrag == null) {
            throw new IllegalArgumentException("Betrag darf nicht null sein");
        }
        Konto k = konten.get(von);
        if (k == null) {
            throw new IllegalArgumentException("Unbekannte Kontonummer: " + von);
        }
        return k.abheben(betrag);
    }

    /**
     * Überweist einen bestimmten Betrag von einem Konto auf ein anderes.
     *
     * @param vonKontonr       die Kontonummer des Absenders
     * @param nachKontonr      die Kontonummer des Empfängers
     * @param betrag           der zu überweisende Betrag
     * @param verwendungszweck der Grund der Überweisung
     * @return true, wenn die Überweisung erfolgreich war, false, wenn nicht
     */
    public boolean geldUeberweisen(long vonKontonr, long nachKontonr, Geldbetrag betrag, String verwendungszweck)
            throws GesperrtException {

        if (betrag == null || betrag.isNegativ()) return false;
        if (vonKontonr == nachKontonr) return false;

        Konto von = konten.get(vonKontonr);
        Konto nach = konten.get(nachKontonr);
        if (von == null || nach == null) return false;

        if (!(von instanceof Girokonto sender) || !(nach instanceof Girokonto receiver)) return false;

        String senderName = von.getInhaber().getName();
        String empfaengerName = nach.getInhaber().getName();

        boolean abgesendet = sender.ueberweisungAbsenden(betrag, empfaengerName,
                nachKontonr, this.bankleitzahl, verwendungszweck);
        if (!abgesendet) return false;

        try {
            receiver.ueberweisungEmpfangen(betrag, senderName, vonKontonr, this.bankleitzahl, verwendungszweck);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    /**
     * Löscht ein Konto.
     *
     * @param nummer die Kontonummer
     * @return true, wenn das Konto erfolgreich gelöscht wurde, false, wenn nicht
     */
    public boolean kontoLoeschen(long nummer) {
        return konten.remove(nummer) != null;
    }

    /**
     * Liefert eine Map zurück, in der die Kontostände aller Konten eines Inhabers addiert wurden.
     *
     * @return eine Map, die die Inhaber als Schlüssel und die Summe der Kontostände als Wert enthält
     */
    public Map<Kunde, Geldbetrag> getGesamtkontostaende() {
        Map<Kunde, Geldbetrag> summe = new HashMap<>();
        for (Konto k : konten.values()) {
            Kunde inhaber = k.getInhaber();
            Geldbetrag stand = k.getKontostand();
            if (summe.containsKey(inhaber)) {
                Geldbetrag alt = summe.get(inhaber);
                summe.put(inhaber, alt.plus(stand));
            } else {
                summe.put(inhaber, stand);
            }
        }
        return summe;
    }

    /**
     * Die Methode zahlt auf alle Konten von Kunden, die in diesem Jahr 18 werden, den betrag ein
     *
     * @param betrag
     */
    public void schenkungAnNeuerwachsene(Geldbetrag betrag) {
        konten.values().stream().filter(k -> k.getInhaber().getGeburtstag().getYear() ==
                        LocalDate.now().minusYears(18).getYear())
                .forEach(k -> k.einzahlen(betrag));

    }

    /**
     * Liefert die Anzahl der Kunden, die jetzt mindestens 67 sind
     *
     * @return Anzahl der Kunden
     */
    public long getAnzahlSenioren() {
        return konten.values().stream()
                .map(Konto::getInhaber)
                .distinct()
                .filter(k -> k.getGeburtstag().getYear() <= LocalDate.now().minusYears(67).getYear())
                .count();
    }

    /**
     * Die Methode liefert eine Liste aller Kunden, die ein Konto mit negativem Kontostand haben
     *
     * @return Liste alle Kunden
     */
    public List<Kunde> getKundenMitLeeremKonto() {
        return konten.values().stream()
                .filter(k -> k.getKontostand().isNegativ())
                .map(Konto::getInhaber)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Liefert die Namen und Geburtstage aller Kunden der Bank, jeweils in einer Zeile
     *
     * @return String mit Namen und Geburtstage aller Kunden
     */
    public String getKundengeburtstage() {
        return konten.values().stream()
                .map(Konto::getInhaber)
                .distinct()
                .sorted(Comparator
                        .comparingInt((Kunde k) -> k.getGeburtstag().getMonthValue())
                        .thenComparingInt(k -> k.getGeburtstag().getDayOfMonth()))
                .map(k -> k.getName() + " " + k.getGeburtstag())
                .collect(Collectors.joining("\n"));
    }

    /**
     * richtet einen Dauerauftrag ein und gibt eine neue ID.
     */
    public synchronized int dauerauftragEinrichten(long vonKontonr, long nachKontonr, Geldbetrag betrag,
                                                   String verwendungszweck, int anzahlTage) {
        if (anzahlTage <= 0) throw new IllegalArgumentException("anzahlTage muss > 0 sein");
        if (betrag == null || betrag.isNegativ()) throw new IllegalArgumentException("Betrag ist ungultig");
        if (verwendungszweck == null) throw new IllegalArgumentException("verwendungszweck darf nicht null sein");
        if (vonKontonr == nachKontonr) throw new IllegalArgumentException("von und nach durfen nicht gleich sein");

        int id = nextDauerauftragId++;

        Runnable job = () -> {
            try {
                // versuchen die Uberweisung
                this.geldUeberweisen(vonKontonr, nachKontonr, betrag, verwendungszweck);
            } catch (Exception e) {
                // leer
            }
        };

        ScheduledFuture<?> future = dauerauftragService.scheduleAtFixedRate(
                job,
                anzahlTage,
                anzahlTage,
                TimeUnit.DAYS);

        dauerauftraege.put(id, future);
        return id;
    }

    /**
     * beendet den Dauerauftrag mit der angegebenen ID.
     */
    public synchronized void dauerauftragBeenden(int id) {
        ScheduledFuture<?> f = dauerauftraege.remove(id);
        if (f == null) throw new IllegalArgumentException("Unbekannte DauerauftragID: " + id);
        f.cancel(false);
    }

    /**
     * sauber beenden
     */
    public void shutdownDauerauftragsService() {
        dauerauftragService.shutdownNow();
    }


    /**
     * Deserialisiert object.
     * @param in the ObjectInputStream
     * @throws IOException I/O Error
     * @throws ClassNotFoundException if Class nicht gefunden
     */
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();

        dauerauftragService = Executors.newScheduledThreadPool(1);
        dauerauftraege = new HashMap<>();
    }


    /**
     * Speichert Zustand der Bank.
     * @param ziel OutputStream
     * @throws IOException I/O Fehler
     * @throws IllegalArgumentException wenn ziel null ist
     */
    public void speichern(OutputStream ziel) throws IOException {
        if (ziel == null) throw new IllegalArgumentException("ziel darf nicht null sein");

        ObjectOutputStream oos = new ObjectOutputStream(ziel);
        oos.writeObject(this);
        oos.flush();
    }


    /**
     * Deserialisiert object.
     * @param quelle InputStream
     * @return new Bank object
     * @throws IOException I/O Error
     * @throws ClassNotFoundException if Class nicht gefunden
     */
    public static Bank einlesen(InputStream quelle) {
        if (quelle == null) return new Bank(0);

        try {
            ObjectInputStream ois = new ObjectInputStream(quelle);
            return (Bank) ois.readObject();
        }
        catch (Exception e){
            return new Bank(0);
        }

    }

    /**
     * Erstellt ein neues Konto mit der angegebenen Fabrik und dem angegebenen Inhaber
     * @param fabrik die Fabrik, die das Konto erstellt
     * @param inhaber der Inhaber des Kontos
     * @return die neue Kontonummer
     * @throws IllegalArgumentException wenn fabrik oder inhaber null sind
     */
    public long kontoErstellen(Kontofabrik fabrik, Kunde inhaber) {
        if (fabrik == null || inhaber == null) throw new IllegalArgumentException();
        long neueNummer = generiereKontonummer();
        Konto konto = fabrik.erstellen(inhaber, neueNummer);
        konten.put(neueNummer, konto);
        return neueNummer;
    }

}
