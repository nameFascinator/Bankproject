package generisch;

import java.util.*;
import java.sql.Time;
import java.sql.Timestamp;

import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Girokonto;
import bankprojekt.basisdaten.Konto;
import bankprojekt.basisdaten.Kunde;
import bankprojekt.basisdaten.Sparbuch;


/**
 * eine sehr primitive Liste
 *
 * @param <T> Datentyp der Elemente in der Liste
 * @author Doro
 */
public class SortierteListe<T extends Comparable<? super T>> {
    /**
     * ein Element der Liste
     *
     * @author Doro
     *
     */
    private class Element {
        private T wert;
        private Element naechster;

        /**
         * erstellt ein Element der Liste mit Inhalt w und
         * Nachfolger n
         * @param w Inhalt des neuen Elementes
         * @param n sein Nachfolger
         */
        public Element(T w, Element n) {
            wert = w;
            naechster = n;
        }
    }

    /**
     * "Zeiger" auf das erste Element der Liste
     */
    private Element anfang = null;

    /**
     * Die von allen Elementen zu erfüllende Bedingung
     */
    private Probe<? super T> bedingung;

    /**
     * erstellt eine leere Liste, deren Elemente die bedingung erfüllen müssen
     *
     * @param bedingung zu überprüfende bedingung für alle Elemente in der Liste
     * @throws IllegalArgumentException wenn bedingung null ist
     */
    public SortierteListe(Probe<? super T> bedingung) {
        if (bedingung == null) throw new IllegalArgumentException();
        this.bedingung = bedingung;
    }

    /**
     * fügt den angegeben Wert in die Liste ein, wenn es die Bedingung erfüllt
     * @param w einzufügender Wert
     */
    public void add(T w) {
        if (bedingung.isOk(w)) {

            Element neu = new Element(w, null);
            Element zeiger = anfang;
            if (zeiger == null) {
                anfang = neu;
            } else if (zeiger.wert.compareTo(w) > 0) {
                neu.naechster = anfang;
                anfang = neu;
            } else {
                while (zeiger.naechster != null && zeiger.naechster.wert.compareTo(w) < 0) {
                    zeiger = zeiger.naechster;
                }
                neu.naechster = zeiger.naechster;
                zeiger.naechster = neu;
            }
        }
    }

    @Override
    public String toString() {
        String ausgabe = "[";
        Element zeiger = anfang;
        while (zeiger != null) {
            ausgabe += zeiger.wert + ", ";
            zeiger = zeiger.naechster;
        }
        ausgabe += "]";
        return ausgabe;
    }

    /**
     * liefert das erste Element dieser Liste zurück und entfernt es gleichzeitig
     * @return das erste Element aus dieser Liste
     * @throws LeerException wenn this keine Elemente enthält.
     */
    public T getSpitze() {
        if (anfang == null) throw new LeerException();
        T erstes = anfang.wert;
        anfang = anfang.naechster;
        return erstes;
    }

    /**
     * Add alle Elemente ins neueMitglieder, wenn sie die Bedingung erfüllen
     * @param neueMitglieder Elementen, die in die Liste aufgenommen werden sollen
     */
    public void addAll(Collection<? extends T> neueMitglieder) {
        if (neueMitglieder == null) return;

        for (T n : neueMitglieder) {add(n);}
    }

    /**
     * entfernt alle Elemente, die die Bedingung erfüllen.
     * @param bedingung Probe, die die Elemente prüft
     */
    public void remove(Probe<? super T> bedingung) {
        if (bedingung == null) return;

       while(anfang!=null && bedingung.isOk(anfang.wert)) {
           anfang = anfang.naechster;
       }

       Element a = anfang;
       while (a != null && a.naechster != null) {
           if (bedingung.isOk(a.naechster.wert)){
               a.naechster = a.naechster.naechster;
           }
           else{a = a.naechster;}
       }
    }

    /**
     * entfernt alle Elemente, die größer als element sind
     * @param element Element
     */
    public <E extends T> void removeAllBigger(E element) {
        if (element == null) return;

        while(anfang != null && anfang.wert.compareTo(element) > 0) {
            anfang = anfang.naechster;
        }

        Element a = anfang;

        while (a != null && a.naechster != null){
            if (a.naechster.wert.compareTo(element) > 0){
                a.naechster = a.naechster.naechster;
            }
            else{a = a.naechster;}
        }
    }

    /**
     * EigeneListe ausprobieren
     *
     * @param args wird nicht verwendet
     */
    public static void main(String args[]) {
        SortierteListe<Integer> l = new SortierteListe<Integer>(new LaesstAllesZu());
        l.add(1);
        l.add(2);
        System.out.println(l);
        l.add(5);
        System.out.println(l);

        SortierteListe<String> woerter = new SortierteListe<>(new FaengtAnMitAProbe());
        woerter.add("Adalbert");
        woerter.add("Bertha");
        woerter.add("Anna");
        woerter.add("Anton");
        woerter.add("Zacharias");
        System.out.println(woerter);

/*		SortierteListe<Exception> dasGingAllesSchief =
				new SortierteListe<>(new FehlerNiedrigsterEbene());
		dasGingAllesSchief.add(new IllegalArgumentException());
		dasGingAllesSchief.add(new ArithmeticException());
		System.out.println(dasGingAllesSchief);
*/

        Kunde ich = new Kunde("Dorothea", "Hubrich", "zuhause", "13.07.76");
        Girokonto g1 = new Girokonto(ich, 1234, new Geldbetrag(0));
        Girokonto g2 = new Girokonto(ich, 999, new Geldbetrag(1000));
        Girokonto g3 = new Girokonto(ich, 34567, new Geldbetrag(70));

        SortierteListe<Girokonto> kontoliste = new SortierteListe<>(new LaesstAllesZu());
        kontoliste.add(g1);
        kontoliste.add(g2);
        kontoliste.add(g3);
        System.out.println(kontoliste);

        SortierteListe<Date> dates = new SortierteListe<>(new LaesstAllesZu());
        List<Time> times = new ArrayList<>();

        times.add(new Time(10, 10, 10));
        times.add(new Time(11, 11, 11));
        times.add(new Time(12, 12, 12));

        dates.addAll(times);

        System.out.println(dates);

        Timestamp ts = new Timestamp(new Date(70, 0, 1, 11, 11, 30).getTime());
        dates.removeAllBigger(ts);

        System.out.println(dates);
        dates.remove(new LaesstAllesZu());
        System.out.println(dates);
        }

    }

