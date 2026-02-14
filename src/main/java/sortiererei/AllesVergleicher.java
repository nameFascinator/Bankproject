package sortiererei;

/**
 * vergleicht Objekte anhand ihrer String-Darstellung
 */
public class AllesVergleicher<T> implements Vergleicher<T> {

	@Override
	public int vergleichen(T a, T b) {
		return a.toString().compareToIgnoreCase(b.toString());
	}

}
