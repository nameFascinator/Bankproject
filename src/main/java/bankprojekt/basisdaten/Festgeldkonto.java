package bankprojekt.basisdaten;

public class Festgeldkonto extends Konto {
    private Geldbetrag gekuendigt = Geldbetrag.NULL_EURO;

    public Festgeldkonto(Kunde inhaber, long kontonummer) {
        super(inhaber, kontonummer);
    }

    public Festgeldkonto() {
        super();
    }

    /**
     * Erhфht den Kontostand um den eingezahlten Betrag.
     * @param betrag der Betrag, um den der Kontostand vermindert werden soll
     * @throws IllegalArgumentException wenn der Betrag ungueltig ist
     */
    public void kuendigen(Geldbetrag betrag) {
        if (betrag == null || betrag.isNegativ()) {
            throw new IllegalArgumentException("Betrag ungueltig");
        }

        Geldbetrag neu = this.gekuendigt.plus(betrag);
        if (neu.compareTo(getKontostand()) > 0) {
            neu = getKontostand();
        }
        this.gekuendigt = neu;
    }

    @Override
    protected boolean istAbhebungErlaubt(Geldbetrag betrag) {
        if (betrag.compareTo(gekuendigt) > 0) return false;
        return super.istAbhebungErlaubt(betrag);
    }

    @Override
    protected void nachAbhebung(Geldbetrag betrag) {
        this.gekuendigt = this.gekuendigt.minus(betrag);
    }
}
