package bankprojekt.basisdaten;


public class Kinderkonto extends Konto {
    private static final Geldbetrag MAX_ABHEBUNG = new Geldbetrag(50);

    @Override
    protected boolean istAbhebungErlaubt(Geldbetrag betrag){
       return betrag.compareTo(MAX_ABHEBUNG) <= 0 && super.istAbhebungErlaubt(betrag);
    }

    public Kinderkonto(Kunde inhaber, long kontonummer){
        super(inhaber, kontonummer);

    }
}