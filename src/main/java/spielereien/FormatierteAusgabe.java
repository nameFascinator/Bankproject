package spielereien;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.Scanner;
import java.util.Locale;
import java.time.LocalTime;


public class FormatierteAusgabe {
    public static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);

        try (PrintWriter pw = new PrintWriter(new FileWriter("ausgabe.txt"));) {
            System.out.println("Gib eine Zahl ein(int): ");
            int n = sc.nextInt();
            System.out.println("Gib eine Zahl ein(double): ");
            double x = sc.nextDouble();

            pw.printf("%d%n", n);
            pw.printf("%012d%n", n);
            pw.printf("%+,d%n", n);
            pw.printf("%X%n", n);

            pw.printf("%f%n", x);
            pw.printf("%+.4f%n", x);

            pw.printf("%e%n", x);

            pw.printf(Locale.US, "%.2f%n", x);

            LocalDate heute = LocalDate.now();
            pw.printf("%te %tB %tY (%ta)%n", heute, heute, heute, heute);

            pw.printf(Locale.FRENCH, "%1$td.%1$tm.%1$ty %1$tA%n", heute);

            LocalTime jetzt = LocalTime.now();
            pw.printf(Locale.ENGLISH, "%1$tl:%1$tM %1$tp%n", jetzt);

        }
    }
}

