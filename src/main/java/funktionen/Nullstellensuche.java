package funktionen;

import java.util.function.DoubleUnaryOperator;

public class Nullstellensuche {

    /**
     * @param f untersuchende Funktion
     * @param a linke Intervallgrenze
     * @param b rechte Intervallgrenze
     * @return Naherung fur die Nullstelle
     * @throws IllegalArgumentException wenn f(a) * f(b) > 0
     */
    public static double findeNullstelle(DoubleUnaryOperator f, double a, double b) {
        double fa = f.applyAsDouble(a);
        double fb = f.applyAsDouble(b);

        if (fa * fb > 0) {throw new IllegalArgumentException("Intervall ist Falsch eingegeben");}

        while (Math.abs(b - a) >= 0.01) {
            double m = (a + b) / 2.0;
            double fm = f.applyAsDouble(m);

            if (fa * fm <= 0) {
                b = m;
                fb = fm;
            } else {
                a = m;
                fa = fm;
            }

        }

        return (a + b) / 2.0;
    }

}
