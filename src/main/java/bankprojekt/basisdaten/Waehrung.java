package bankprojekt.basisdaten;

/**
 * Enum der Waehrungen mit Umrechnungskurs
 */
public enum Waehrung {
    EURO("EUR", 1.0), LEW("BGN", 1.95583), FRANC("KMF", 495.1), KRONE("DKK", 7.46038);
    private final String name;
    private final double kurs;


    /**
     * Konstruktor der Waehrung
     * @param name
     * @param kurs
     */
    Waehrung(String name, double kurs){
        this.name = name;
        this.kurs = kurs;
    }


    /**
     * Gibt den Namen der Waehrung zurueck
     * @return NAME
     */
    public String getName(){
        return name;
    }


    /**
     * Gibt den KURS der Waehrung zurueck
     * @return KURS
     */
    public double getKurs(){
        return kurs;
    }


    @Override
    public String toString(){
        return this.name;
    }
}
