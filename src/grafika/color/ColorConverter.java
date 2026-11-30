package grafika.color;

/** Konwersje RGB <-> CMYK wg wzorów z treści zadania. Wartości w zakresie [0,1]. */
public final class ColorConverter {

    private ColorConverter() {
    }

    /** @return {C, M, Y, K} */
    public static double[] rgbToCmyk(double r, double g, double b) {
        double k = Math.min(1 - r, Math.min(1 - g, 1 - b));
        if (k >= 1.0) {                       // czerń: unikamy dzielenia przez 0
            return new double[]{0, 0, 0, 1};
        }
        double d = 1 - k;
        return new double[]{(1 - r - k) / d, (1 - g - k) / d, (1 - b - k) / d, k};
    }

    /** @return {R, G, B} */
    public static double[] cmykToRgb(double c, double m, double y, double k) {
        return new double[]{
                1 - Math.min(1, c * (1 - k) + k),
                1 - Math.min(1, m * (1 - k) + k),
                1 - Math.min(1, y * (1 - k) + k)};
    }
}