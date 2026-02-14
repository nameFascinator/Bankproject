package spielereien;

import java.time.LocalDate;

import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Kunde;
import bankprojekt.exceptions.GesperrtException;
import bankprojekt.verwaltung.Bank;
import bankprojekt.fabriken.GirokontoFabrik;

/**
 * probiert die Stream-Methoden der Bank-Klasse aus
 */
public class Bankspielereien {
    /**
     * Methoden zur Stream-Aufgabe ausprobieren
     * @param args wird nicht verwendet
     */
    public static void main(String[] args) throws GesperrtException {
        Bank bank = new Bank(12345);

        int aktuellesJahr = LocalDate.now().getYear();
        Kunde opa = new Kunde("Opa", "Otto", "Altersheim", LocalDate.of(aktuellesJahr - 70, 3, 1));
        Kunde oma = new Kunde("Oma", "Emma", "Altersheim", LocalDate.of(aktuellesJahr - 67, 12, 5));
        Kunde kind = new Kunde("Kind", "Klein", "zuhause", LocalDate.of(aktuellesJahr - 8, 2, 28));
        Kunde teenager = new Kunde("Teenager", "Mittel", "zuhause", LocalDate.of(aktuellesJahr - 15, 6, 18));
        Kunde geradeErwachsen = new Kunde("Erwachsen", "Neu", "zuhause", LocalDate.of(aktuellesJahr - 18, 1, 1));
        Kunde nochNichtGanzErwachsen = new Kunde("Erwachsen", "Fast", "zuhause", LocalDate.of(aktuellesJahr - 18, 12, 31));
        Kunde mama = new Kunde("Mama", "Erna", "zuhause", LocalDate.of(aktuellesJahr - 42, 3, 5));
        Kunde papa = new Kunde("Papa", "Hugo", "zuhause", LocalDate.of(aktuellesJahr - 43, 7, 15));
        Kunde senior = new Kunde("Uropa", "Heinz", "Neben dem Friedhof", LocalDate.of(aktuellesJahr - 95, 2, 28));

        GirokontoFabrik giroFabrik = new GirokontoFabrik(new Geldbetrag(500));

        bank.kontoErstellen(giroFabrik, opa);
        bank.kontoErstellen(giroFabrik, opa);
        bank.kontoErstellen(giroFabrik, opa);
        bank.kontoErstellen(giroFabrik, oma);
        bank.kontoErstellen(giroFabrik, kind);
        bank.kontoErstellen(giroFabrik, kind);
        bank.kontoErstellen(giroFabrik, teenager);
        bank.kontoErstellen(giroFabrik, geradeErwachsen);
        bank.kontoErstellen(giroFabrik, nochNichtGanzErwachsen);
        bank.kontoErstellen(giroFabrik, mama);
        bank.kontoErstellen(giroFabrik, mama);
        bank.kontoErstellen(giroFabrik, mama);
        bank.kontoErstellen(giroFabrik, mama);
        bank.kontoErstellen(giroFabrik, papa);
        bank.kontoErstellen(giroFabrik, senior);

        System.out.println("Anzahl Senioren:");
        System.out.println(bank.getAnzahlSenioren());

        System.out.println();
        System.out.println("Kundengeburtstage:");
        System.out.println(bank.getKundengeburtstage());

        System.out.println();
        System.out.println("Kunden mit leerem Konto:");
        System.out.println(bank.getKundenMitLeeremKonto());

        System.out.println();
        bank.schenkungAnNeuerwachsene(new Geldbetrag(100));
    }
}
