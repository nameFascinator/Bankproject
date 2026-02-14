package bankprojekt.fabriken;

import bankprojekt.basisdaten.Konto;
import bankprojekt.basisdaten.Kunde;
import bankprojekt.basisdaten.Sparbuch;
import bankprojekt.nuetzliches.Kalender;

public class SparbuchFabrik implements Kontofabrik {

    private final Kalender kalender;

    public SparbuchFabrik() {
        this(new Kalender());
    }

    public SparbuchFabrik(Kalender kalender) {
        if (kalender == null) throw new IllegalArgumentException("Kalender darf nicht null sein");
        this.kalender = kalender;
    }

    @Override
    public Konto erstellen(Kunde inhaber, long kontonummer) {
        return new Sparbuch(inhaber, kontonummer, kalender);
    }
}
