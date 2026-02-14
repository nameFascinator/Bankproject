package buchhandlungMitExecutors;

/**
 * Käufer in der Ein-Buch-Buchhandlung.
 *
 */
public class Kaeufer
{
	/**
	 * die Buchhandlung
	 */
	private Buchhandlung handlung;
	private static int nummer = 0;
	private int nr;

	
	/**
	 * erstellt einen Käufer, der in der angegebenen Buchhandlung "einkauft"
	 * @param handlung die Buchhandlung, in der this einkauft
	 */
	public Kaeufer(Buchhandlung handlung)
	{
		this.handlung = handlung;
		this.nr = ++Kaeufer.nummer;

	}
	
	/**
	 * Der Käufer nimmt nacheinander viele Bücher aus dem Regal
	 * @param insgesamt Anzahl der zu kaufenden Bücher
	 */
	public void kaufen(int insgesamt)
	{
		int i = 0;
		while (i < insgesamt && !handlung.isGeschlossen())
		{
			int anzahl;
			handlung.getSperrung().lock();
				anzahl = handlung.getAnzahlBuecher();
				while(anzahl <= 0 && !handlung.isGeschlossen())
				{
					try {
						handlung.getGenugBuecherDa().await();
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
					anzahl = handlung.getAnzahlBuecher();
				}
				anzahl = anzahl - 1;
				try {
					Thread.sleep(5);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
				handlung.setAnzahlBuecher(anzahl);
			handlung.getSperrung().unlock();
			System.out.println("Käufer Nr. " + nr + " hinterlässt: "+anzahl);

			i++;
		}
		System.out.println("Käufer Nr. " + nr + " verlässt den Laden");
	}
}