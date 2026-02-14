package spielereien;

import java.util.List;

/**
 * zeigt die Möglichkeiten von Typparametern
 */
public class TypparameterSpielereien {
	/**
	 * probiert ein wenig parametrisierten Methoden herum
	 * @param args wird nicht verwendet
	 */
	public static void main(String[] args) {
		List<Integer> ganze = List.of(1,2,3,4,5,6,7);
		int ergebnis = summe(ganze);
		System.out.println(ergebnis);
		
		
		List<Double> komma = List.of(1.1, 2.2, 3.3, 4.4);
		//double zusammen = summe(komma);
		
		ausgeben(ganze);
		
		int ersteZahl = 
			TypparameterSpielereien.<Integer>erstesElement(ganze);
		double ersteKomma = erstesElement(komma);
	}
	
	/**
	 * summiert die in der Liste zahlen enthaltenen Zahlen auf
	 * @param zahlen Liste von Zahlen
	 * @return Summe der in zahlen enthaltenen Zahlen
	 * @throws NullPointerException wenn liste null ist
	 */
	public static int summe(List<Integer> zahlen) {
		int gesamt = 0;
		for(int i = 0; i < zahlen.size(); i++) {
			gesamt +=  zahlen.get(i);
		}
		return gesamt;
	}
	
	/**
	 * gibt alle Elemente von liste auf der Konsole aus
	 * @param liste eine Liste
	 * @param <T> Datentyp der Elemente in liste
	 * @throws NullPointerException wenn liste null ist
	 */
	public static <T> void ausgeben(List<T> liste) {
		for(T o: liste) {
			System.out.println(o);
		}
	}
	
	/**
	 * gibt das erste Element der Liste zurück
	 * @param liste eine Liste von Elementen
	 * @param <E> Datentyp der Elemente in liste
	 * @return das erste Element aus liste
	 * @throws NullPointerException wenn liste null ist
	 * @throws IndexOutOfBoundsException wenn liste leer ist 
	 */
	public static <E> E erstesElement(List<E> liste){
		return liste.get(0);
	}

}
