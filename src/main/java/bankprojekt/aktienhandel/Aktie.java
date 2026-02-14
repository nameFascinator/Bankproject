package bankprojekt.aktienhandel;
import bankprojekt.basisdaten.Geldbetrag;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * Eine Aktie, die ständig ihren Kurs verändert
 * @author Doro
 */
public class Aktie {
	private static Map<String, Aktie> alleAktien = new ConcurrentHashMap<>();
	private static final ScheduledExecutorService kursService =	Executors.newScheduledThreadPool(1);
	private String wkn;
	private volatile Geldbetrag kurs;
	private final int zeitSekunden;
	private ScheduledFuture<?> kursTask;
	
	/**
	 * gibt die Aktie mit der gewünschten Wertpapierkennnummer zurück
	 * @param wkn Wertpapierkennnummer
	 * @return Aktie mit der angegebenen Wertpapierkennnummer oder null, wenn es diese WKN nicht gibt.
	 */
	public static Aktie getAktie(String wkn){
		return alleAktien.get(wkn);
	}
	
	/**
	 * erstellt eine neu Aktie mit den angegebenen Werten
	 * @param wkn Wertpapierkennnummer
	 * @param k aktueller Kurs
	 * @throws IllegalArgumentException wenn einer der Parameter null bzw. negativ ist
	 * 		                            oder es eine Aktie mit dieser WKN bereits gibt
	 */
	public Aktie(String wkn, Geldbetrag k) {
		if(wkn == null || k == null || k.isNegativ() || alleAktien.containsKey(wkn)) throw new IllegalArgumentException();
		this.wkn = wkn;
		this.kurs = k;
		alleAktien.put(wkn, this);

		// jede Aktie hat eigenen Rhythmus (1 - 5 Sekunden)
		this.zeitSekunden = ThreadLocalRandom.current().nextInt(1, 6);
		startKursAenderung();
	}

	/**
	 * startet die Kursanderung für diese Aktie.
	 * Jede zeitSekunden wird der Kurs um -3% bis +3% verändert.
	 */
	private void startKursAenderung(){
		kursTask = kursService.scheduleAtFixedRate(() -> {
			try {
				double prozent = ThreadLocalRandom.current().nextDouble(-3.0, 3.0);
				Geldbetrag alt = this.kurs;
				double neuWert = alt.getBetrag() * (1.0 + prozent / 100.0);
				if(neuWert < 0) neuWert = 0;
				this.kurs = new Geldbetrag(neuWert);

			} catch (RuntimeException e) {}
		}, zeitSekunden, zeitSekunden, TimeUnit.SECONDS);
	}

	/**
	 * Wertpapierkennnummer
	 * @return WKN der Aktie
	 */
	public String getWkn() {
		return wkn;
	}

	/**
	 * aktueller Kurs
	 * @return Kurs der Aktie
	 */
	public Geldbetrag getKurs() {
		return kurs;
	}

	/**
	 * Stoppt die Kursanderung fur diese Aktie.
	 */
	public void stoppen(){
		if(kursTask != null) kursTask.cancel(false);
    }

	/**
	 * Stoppt den Kurs-Service fur alle Aktien.
	 */
	public static void shutdownKursService(){
		kursService.shutdownNow();
	}
}
