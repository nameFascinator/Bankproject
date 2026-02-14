package bankprojekt.fabriken;

import bankprojekt.basisdaten.Konto;
import bankprojekt.basisdaten.Kunde;

@FunctionalInterface
public interface Kontofabrik {
    Konto erstellen(Kunde inhaber, long kontonummer);
}
