package spielereien;

import bankprojekt.aktienhandel.Aktie;
import bankprojekt.aktienhandel.Aktienkonto;
import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Kunde;

import java.time.LocalDate;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Kleines Hauptprogramm
 */
public class AktienhandelSpielerei {
    public static void main(String[] args) throws Exception {
        // 1) Drei Aktien
        Aktie a1 = new Aktie("AAA111", new Geldbetrag(100));
        Aktie a2 = new Aktie("BBB222", new Geldbetrag(50));
        Aktie a3 = new Aktie("CCC333", new Geldbetrag(200));

        // 2) Aktienkonto anlegen und Geld einzahlen
        Kunde k = new Kunde("Max", "Mustermann", "Berlin", LocalDate.of(1990, 1, 1));
        Aktienkonto konto = new Aktienkonto(k, 9000001);
        konto.einzahlen(new Geldbetrag(10000));

        // 3) Kursanzeige
        var printer = Executors.newSingleThreadScheduledExecutor();
        printer.scheduleAtFixedRate(() -> {
            System.out.println();
            System.out.println("--- Kurse ---");
            System.out.println(a1.getWkn() + ": " + a1.getKurs());
            System.out.println(a2.getWkn() + ": " + a2.getKurs());
            System.out.println(a3.getWkn() + ": " + a3.getKurs());
            System.out.println("Kontostand: " + konto.getKontostand());
            System.out.println("Depot: " + konto.getDepot());
        }, 0, 3, TimeUnit.SECONDS);

        // 4) Bestand aufbauen
        konto.kaufauftrag("CCC333", 20, new Geldbetrag(10000)).get();

        // 5) mehrere Auftrage gleichzeitig
        Future<Geldbetrag> kauf1 = konto.kaufauftrag("AAA111", 10, new Geldbetrag(98));
        Future<Geldbetrag> kauf2 = konto.kaufauftrag("BBB222", 30, new Geldbetrag(49));
        Future<Geldbetrag> verkauf1 = konto.verkaufauftrag("CCC333", new Geldbetrag(205));

        // 6) Ergebnisse abwarten
        System.out.println();
        System.out.println("Kauf1 bezahlt: " + kauf1.get());
        System.out.println("Kauf2 bezahlt: " + kauf2.get());
        System.out.println("Verkauf1 Erloes: " + verkauf1.get());

        // 7) Aufraumen
        printer.shutdownNow();
        konto.shutdown();
        a1.stoppen();
        a2.stoppen();
        a3.stoppen();
        Aktie.shutdownKursService();
    }
}
