package spielereien;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import bankprojekt.basisdaten.Geldbetrag;
import bankprojekt.basisdaten.Kunde;
import bankprojekt.fabriken.GirokontoFabrik;
import bankprojekt.fabriken.SparbuchFabrik;
import bankprojekt.verwaltung.Bank;

public class BankspielereienStream {
    public static void main(String[] args) throws IOException {
        Bank bank1 = new Bank(1);
        Bank bank2 = new Bank(2);

        Kunde max = new Kunde("Max", "Mustermann", "Musterstrasse 1", LocalDate.of(1990, 1, 1));

        bank1.kontoErstellen(new GirokontoFabrik(new Geldbetrag(500)), max);
        bank2.kontoErstellen(new SparbuchFabrik(), max);

        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream("bankdatei.zip"))) {
            zip.putNextEntry(new ZipEntry("ersteBank.dat"));
            bank1.speichern(zip);
            zip.closeEntry();

            zip.putNextEntry(new ZipEntry("zweiteBank.dat"));
            bank2.speichern(zip);
            zip.closeEntry();
        }

        try (ZipInputStream zinp = new ZipInputStream(new FileInputStream("bankdatei.zip"))) {
            ZipEntry entry1 = zinp.getNextEntry();
            Bank gelesen1 = Bank.einlesen(zinp);
            System.out.println("Entry1: " + entry1.getName());
            System.out.println(gelesen1.getAlleKonten());
            zinp.closeEntry();

            ZipEntry entry2 = zinp.getNextEntry();
            Bank gelesen2 = Bank.einlesen(zinp);
            System.out.println("Entry2: " + entry2.getName());
            System.out.println(gelesen2.getAlleKonten());
            zinp.closeEntry();
        }
    }
}
