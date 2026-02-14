package sortiererei;

import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Konto;

/**
* ein Vergleicher für zwei Konten
*/
public class KontoVergleicher implements Vergleicher<Konto> {

	@Override
	public int vergleichen(Konto a, Konto b) {
        Geldbetrag standA = a.getKontostand();
        Geldbetrag standB = b.getKontostand();
        if(standA.compareTo(standB) > 0)
            return 1;
        else if(standA.compareTo(standB) < 0)
            return -1;
        else
            return 0;
		}

}
