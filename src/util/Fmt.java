package util;

import java.text.NumberFormat;
import java.util.Locale;

public final class Fmt {

    private static final NumberFormat NF = NumberFormat.getNumberInstance(Locale.US);

    private Fmt() {}

    public static String f0(double v) {
        NF.setMinimumFractionDigits(0);
        NF.setMaximumFractionDigits(0);
        return NF.format(Math.round(v));
    }

    public static String f2(double v) {
        NF.setMinimumFractionDigits(2);
        NF.setMaximumFractionDigits(2);
        return NF.format(v);
    }

    public static String f4(double v) {
        NF.setMinimumFractionDigits(4);
        NF.setMaximumFractionDigits(4);
        return NF.format(v);
    }

    public static String duration(double totalSec) {
        long sec  = Math.round(totalSec);
        long days = sec / 86_400;  sec %= 86_400;
        long hrs  = sec / 3_600;   sec %= 3_600;
        long min  = sec / 60;      sec %= 60;

        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append("d ");
        if (hrs  > 0) sb.append(hrs).append("h ");
        if (min  > 0) sb.append(min).append("m ");
        sb.append(sec).append("s");
        return sb.toString().trim();
    }

    public static String kmPerSec(double ms) {
        return f2(ms / 1_000.0) + " km/s";
    }

    public static String km(double metres) {
        return f0(metres / 1_000.0) + " km";
    }

    public static String au(double au) {
        return f4(au) + " AU";
    }

    public static String deg(double d) {
        NF.setMinimumFractionDigits(2);
        NF.setMaximumFractionDigits(2);
        return NF.format(d) + "°";
    }
}
