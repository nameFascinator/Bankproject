package bankprojekt.basisdaten;

import java.math.BigInteger;
import bankprojekt.exceptions.GesperrtException;
import bankprojekt.exceptions.UngueltigeKontonummerException;
import java.io.Serializable;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;


/**
 * stellt ein allgemeines Bank-Konto dar
 */
public abstract class Konto implements Comparable<Konto>, Serializable{
    private static final long serialVersionUID = 1L;
    private transient Object abhebenLock;
    private transient ReadOnlyObjectWrapper<Geldbetrag> kontostandRO;
    private transient ReadOnlyBooleanWrapper kontostandImPlusRO;
    private transient BooleanProperty gesperrtBP;

	/**
	 * die Kontonummer
	 */
	private final long nummer;
	
	/**
	 * Wenn das Konto gesperrt ist (gesperrt = true), können keine Aktionen daran mehr vorgenommen werden,
	 * die zum Schaden des Kontoinhabers wären (abheben, Inhaberwechsel)
	 */
	private boolean gesperrt;
	
	/** 
	 * der Kontoinhaber
	 */
	private Kunde inhaber;

	/**
	 * der aktuelle Kontostand
	 */
	private Geldbetrag kontostand;

	/**
	 * Setzt die beiden Eigenschaften kontoinhaber und kontonummer auf die angegebenen Werte,
	 * der anfängliche Kontostand wird auf 0 gesetzt.
	 *
	 * @param inhaber der Inhaber
	 * @param kontonummer die gewünschte Kontonummer
	 * @throws IllegalArgumentException wenn der inhaber null ist 
	 * @throws UngueltigeKontonummerException wenn kontonummer ungültig ist
	 */
	public Konto(Kunde inhaber, long kontonummer) {
		if(inhaber == null)
			throw new IllegalArgumentException("Inhaber darf nicht null sein!");
		if(kontonummer < 0 || kontonummer > 9_999_999_999L)
			throw new UngueltigeKontonummerException();
		this.inhaber = inhaber;
		this.nummer = kontonummer;
		this.kontostand = Geldbetrag.NULL_EURO;
		this.gesperrt = false;
	}
	
	/**
	 * setzt alle Eigenschaften des Kontos auf Standardwerte
	 */
	public Konto() {
		this.inhaber = Kunde.MUSTERMANN;
		this.nummer = 1234567;
		this.kontostand = Geldbetrag.NULL_EURO;
		this.gesperrt = false;
	}
	
	/**
	 * liefert die Kontonummer zurück
	 * @return   Kontonummer
	 */
	public long getKontonummer() {
		return nummer;
	}

	/**
	 * liefert zurück, ob das Konto gesperrt ist oder nicht
	 * @return true, wenn das Konto gesperrt ist
	 */
	public boolean isGesperrt() {
		return gesperrtBP == null ? gesperrt : gesperrtBP.get();
	}

	/**
	 * liefert den Kontoinhaber zurück
	 * @return der Inhaber
	 */
	public Kunde getInhaber() {
		return this.inhaber;
	}
	
	/**
	 * setzt den Kontoinhaber
	 * @param kinh neuer Kontoinhaber
	 * @throws GesperrtException wenn das Konto gesperrt ist
	 * @throws IllegalArgumentException wenn kinh null ist
	 */
	public void setInhaber(Kunde kinh) throws GesperrtException{
		if (kinh == null)
			throw new IllegalArgumentException("Der Inhaber darf nicht null sein!");
		if(this.isGesperrt())
			throw new GesperrtException(this.nummer);        
		this.inhaber = kinh;

	}
	
	/**
	 * liefert den aktuellen Kontostand
	 * @return   Kontostand
	 */
	public Geldbetrag getKontostand() {
		return kontostandRO == null ? kontostand : kontostandRO.get();
	}
	
	/**
	 * setzt den aktuellen Kontostand
	 * @param kontostand neuer Kontostand, darf nicht null sein
	 */
    protected void setKontostand(Geldbetrag kontostand) {
        if (kontostand == null) {return;}

        if (kontostandRO != null) {
            kontostandRO.set(kontostand);
        } else {
        this.kontostand = kontostand;
        }
        updateKontostandImPlus(kontostand);
    }

    /**
     * Aktualisiert die Property
     * @param neuerStand neuer Kontostand
     */
    private void updateKontostandImPlus(Geldbetrag neuerStand) {
        if (kontostandImPlusRO != null) {kontostandImPlusRO.set(!neuerStand.isNegativ());}
}

	/**
	 * liefert eine String-Ausgabe, wenn das Konto gesperrt ist
	 * @return "GESPERRT", wenn das Konto gesperrt ist, ansonsten ""
	 */
	public String getGesperrtText()	{
		if (this.isGesperrt())
			return "GESPERRT";
		else
			return "";
	}
	
	/**
	 * liefert die ordentlich formatierte Kontonummer
	 * @return auf 10 Stellen formatierte Kontonummer
	 */
	public String getKontonummerFormatiert()
	{
		return String.format("%10d", this.nummer);
	}
	
	/**
	 * Deutsche IBAN aus der eigenen Kontonummer und der BLZ
	 * @param blz höchstens 8-stellige Bankleitzahl
	 * @return deutsche IBAN, "", wenn blz zu groß oder negativ ist
	 */
	public String getIban(long blz)	{
		if(blz > 99999999L || blz < 0)
			return "";
		String zusammen = String.format("%08d", blz) 
							+ String.format("%010d", this.nummer) 
							+ "131400";
		BigInteger alsZahl = new BigInteger(zusammen);
		BigInteger rest = alsZahl.remainder(new BigInteger("97"));
		int pruefziffern = 98 - rest.intValue();
		String iban = String.format("DE%02d%08d%010d", 
								pruefziffern, blz, this.nummer);
		return iban;
	}

	/**
	 * Erhöht den Kontostand um den eingezahlten Betrag.
	 * @param betrag double
	 * @throws IllegalArgumentException wenn der betrag negativ oder null ist 
	 */
	public void einzahlen(Geldbetrag betrag) {
		if (betrag == null || betrag.isNegativ()) {throw new IllegalArgumentException("Falscher Betrag");}
		setKontostand(getKontostand().plus(betrag));
	}

	/**
	 * sperrt das Konto, Aktionen zum Schaden des Benutzers sind nicht mehr möglich.
	 */
    public void sperren() {
        if (gesperrtBP != null) {
            gesperrtBP.set(true);
        } else {
            this.gesperrt = true;
        }
    }

	/**
	 * entsperrt das Konto, alle Kontoaktionen sind wieder möglich.
	 */
    public void entsperren() {
        if (gesperrtBP != null) {
            gesperrtBP.set(false);
        } else {
            this.gesperrt = false;
        }
    }
	@Override
	public String toString() {
		String ausgabe;
		ausgabe = "Kontonummer: " + this.getKontonummerFormatiert()
				+ System.getProperty("line.separator");
		ausgabe += "Inhaber: " + this.inhaber+System.lineSeparator();
		ausgabe += "Aktueller Kontostand: " + getKontostand() + " ";
		ausgabe += this.getGesperrtText();
		return ausgabe;
	}
	
	/**
	 * Igitt! Pfui Bah :)!
	 */
	public void ausgebenAufDerKonsole() {
		System.out.println(this.toString());
	}
	
	/**
	 * Vergleich von this mit other; Zwei Konten gelten als gleich,
	 * wen sie die gleiche Kontonummer haben
	 * @param other das Vergleichskonto
	 * @return true, wenn beide Konten die gleiche Nummer haben
	 */
	@Override
	public boolean equals(Object other)	{
		if(this == other)
			return true;
		if(other == null)
			return false;
		if(this.getClass() != other.getClass())
			return false;
		if(this.nummer == ((Konto)other).nummer)
			return true;
		else
			return false;
	}
	
	@Override
	public int hashCode()	{
		return 31 + (int) (this.nummer ^ (this.nummer >>> 32));
	}
	
	@Override
	public int compareTo(Konto anderes) {
		if(this.nummer < anderes.nummer)
			return -17;
		if(this.nummer > anderes.nummer)
			return 61243;
		else
			return 0;
	}

    /**
     * Liefert ein Synchronisations-Objekt
     * @return das Synchronisations-Objekt
     */
    protected Object getAbhebenLock() {
        if(abhebenLock == null)
            abhebenLock = new Object();
        return abhebenLock;
    }

    /**
     * Vorbereitetung vor einer Abhebung.
     * @param betrag der Betrag, den man abheben moechte
     */
    protected void vorbereitenAbhebung(Geldbetrag betrag) {}

    /**
     * true, wenn eine Abhebung um den gegebenen Betrag moeglich ist
     * @param betrag der Betrag, den man abheben moechte
     * @return true, wenn eine Abhebung moeglich ist, false, wenn nicht
     */
    protected boolean istAbhebungErlaubt(Geldbetrag betrag) {
        return !getKontostand().minus(betrag).isNegativ();
    }

    /**
     * Verringert den Kontostand um den gegebenen Betrag.
     * @param betrag der Betrag, um den der Kontostand vermindert werden soll.
     */
    protected void kontostandVerringern(Geldbetrag betrag) {
        setKontostand(getKontostand().minus(betrag));
    }

    /**
     * wird nach einer erfolgreichen Abhebung aufgerufen.
     * @param betrag der Betrag, um den der Kontostand vermindert wurde.
     */
    protected void nachAbhebung(Geldbetrag betrag){}

    /**
     * Abheben um einen bestimmten Betrag.
     * @param betrag der Betrag, um den der Kontostand vermindert werden soll
     * @return true, wenn die Abhebung erfolgreich war, false, wenn nicht
     * @throws GesperrtException wenn das Konto gesperrt ist
     * @throws IllegalArgumentException wenn der Betrag ungueltig ist
     */
    public final boolean abheben(Geldbetrag betrag) throws GesperrtException {
        if (betrag == null || betrag.isNegativ()) {
            throw new IllegalArgumentException("Betrag ungultig");
        }
        if (this.isGesperrt()) {
            throw new GesperrtException(this.getKontonummer());
        }
        synchronized (getAbhebenLock()) {
            vorbereitenAbhebung(betrag);
            if (!istAbhebungErlaubt(betrag)) {
                return false;
            }
            kontostandVerringern(betrag);
            nachAbhebung(betrag);
            return true;
        }
    }

    /**
     * Gibt die Kontostand property als ReadOnlyObjectProperty.
     **/
    public ReadOnlyObjectProperty<Geldbetrag> kontostandProperty() {
    if (kontostandRO == null) {
        kontostandRO = new ReadOnlyObjectWrapper<>(this, "kontostand", kontostand);
        kontostandRO.addListener((obs, oldV, newV) -> {
            this.kontostand = newV;
            updateKontostandImPlus(newV);
        });
    }
    return kontostandRO.getReadOnlyProperty();
}

    /**
     * Returns true wenn Kontostand property ist null, else false.
     */
    public boolean isKontostandImPlus() {
        if (kontostandImPlusRO != null) {
            return kontostandImPlusRO.get();
        }
        return !getKontostand().isNegativ();
    }

    /**
     * * Returns true wenn kontostand negativ ist, else false.
     */
    public ReadOnlyBooleanProperty kontostandImPlusProperty() {
            if (kontostandImPlusRO == null) {
                kontostandImPlusRO = new ReadOnlyBooleanWrapper(this, "kontostandImPlus", !getKontostand().isNegativ());
            }
            return kontostandImPlusRO.getReadOnlyProperty();
        }

    /**
     * Liefert die ReadOnly BooleanProperty, die den Status des Kontos als gesperrt anzeigt.
     * @return die ReadOnly BooleanProperty
     */
    public BooleanProperty gesperrtProperty() {
        if (gesperrtBP == null) {
            gesperrtBP = new SimpleBooleanProperty(this, "gesperrt", gesperrt);
            gesperrtBP.addListener((obs, oldV, newV) -> this.gesperrt = newV);
        }
        return gesperrtBP;
    }

}
