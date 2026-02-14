package bankprojekt.fabriken;

import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Girokonto;
import bankprojekt.basisdaten.Konto;
import bankprojekt.basisdaten.Kunde;

public class GirokontoFabrik implements Kontofabrik {

    private final Geldbetrag dispo;

    public GirokontoFabrik(Geldbetrag dispo) {
        if (dispo == null || dispo.isNegativ()) throw new IllegalArgumentException("Dispo ungültig");
        this.dispo = dispo;
    }

    @Override
    public Konto erstellen(Kunde inhaber, long kontonummer) {
        return new Girokonto(inhaber, kontonummer, dispo);
    }
}
