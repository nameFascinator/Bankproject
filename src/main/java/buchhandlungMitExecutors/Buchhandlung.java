package buchhandlungMitExecutors;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Diese Klasse simuliert eine Buchandlung als Test für Thread-Programmierung.
 * Leider gibt es hier nur ein Buch zu kaufen, so dass nur die Anzahl der im Regal
 * stehenden Exemplare des Buches interessant ist.
 *
 */
public class Buchhandlung {
	/**
	 * Anzahl der Bücher im Regal
	 */
	private int anzahlBuecher = 0;
	/**
	 * ob die Buchhandlung geschlossen ist oder nicht
	 */
	private boolean geschlossen = false;

	/**
	 * @return true, wenn die Buchhandlung geschlossen ist
	 */
	public boolean isGeschlossen() {
		return geschlossen;
	}

	/**
	 * schließt oder öffnet die Buchhandlung
	 * @param geschlossen true = geschlossen, false = offen
	 */
	public void setGeschlossen(boolean geschlossen) {
		this.geschlossen = geschlossen;
	}

	/**
	 * liefert die Anzahl der im Regal stehenden Bücher
	 * @return Anzahl der Bücher im Regal
	 */
	public int getAnzahlBuecher() {
		return anzahlBuecher;
	}

	/**
	 * ändert die Anzahl der Bücher im Regal
	 * @param anzahlBuecher neue Anzahl Bücher
	 */
	public void setAnzahlBuecher(int anzahlBuecher) {
		sperrung.lock();
		this.anzahlBuecher = anzahlBuecher;
		genugBuecherDa.signalAll();
		sperrung.unlock();
	}
	
	private ReentrantLock sperrung = new ReentrantLock();
	private Condition genugBuecherDa = sperrung.newCondition();

	/**
	 * genugBuecherDa
	 * @return genugBuecherDa
	 */
	public Condition getGenugBuecherDa() {
		return genugBuecherDa;
	}

	/**
 	* stellt ein Buch ins Regal
 	*/
	public void auffuellen()
	{
		int anzahl;
		sperrung.lock();
			anzahl = this.getAnzahlBuecher();
			anzahl = anzahl + 1;
			this.setAnzahlBuecher(anzahl);
		sperrung.unlock(); //Empfehlung: in finally
		System.out.println("im Regal: "+anzahl);
	}
	
	/**
	 * sperrung
	 * @return sperrung
	 */
	public ReentrantLock getSperrung() {
		return sperrung;
	}

	/**
	 * schliesst die Buchhandlung 
	 */
	public void schliessen()
	{
		this.setGeschlossen(true);
	}
	
	/**
	 * lässt Buchhändler und Käufer arbeiten
	 * @param args wird nicht benutzt
	 */
	public static void main(String[] args){
		Buchhandlung harryPotterHandlung = new Buchhandlung();
		
		 
		Runnable kaeuferTask = 
				() -> {
                        Kaeufer kaeufer = new Kaeufer(harryPotterHandlung);
                        kaeufer.kaufen(100);
                      };
		//Thread tk = new Thread(kaeuferTask);
		//tk.start();
        ExecutorService service = Executors.newCachedThreadPool();
		service.submit(kaeuferTask);
		service.submit(kaeuferTask);
		service.submit(kaeuferTask);
		service.submit(kaeuferTask);
		service.submit(kaeuferTask);
        
		service.shutdown();
		
		ScheduledExecutorService sservice = 
				Executors.newScheduledThreadPool(3);
		Future<?> haendler = sservice.scheduleWithFixedDelay(
				() -> harryPotterHandlung.auffuellen(),
				0, 5, TimeUnit.MILLISECONDS);
		
		Future<Integer> anzahlF = sservice.schedule(() -> {
				haendler.cancel(false);  //ein Task
				sservice.shutdown();  //alle Tasks - auch zukünftige
				harryPotterHandlung.schliessen();
				return harryPotterHandlung.getAnzahlBuecher();
			}, 2, TimeUnit.SECONDS);
		
		try {
			System.out.println("In der Buchhandlung stehen jetzt "
					+ anzahlF.get()
					+ " Bücher");
		} catch (InterruptedException | ExecutionException e) {
			//kann ich hier gerade ignorieren...
		}
		
/*		Runnable feierabend = 
 * 					() -> harryPotterHandlung.schliessen(200);
		Thread tf = new Thread(feierabend);
		tf.start();
*/		
/*		Runnable feierabend2 = new Feierabend2(Thread.currentThread());
		Thread tf2 = new Thread(feierabend2);
		tf2.start();
*/	
	}

}










