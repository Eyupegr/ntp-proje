package okul;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

final class Para {
    static BigDecimal tutar(BigDecimal sayi) {
        OkulHatasi.gerekli(sayi.signum() >= 0 && sayi.scale() <= 2 && sayi.precision() <= 14,
                "Negatif olmayan, en fazla iki ondalıklı bir tutar girin.");
        return sayi.setScale(2, RoundingMode.UNNECESSARY);
    }

    static String yaz(BigDecimal sayi) {
        NumberFormat bicim = NumberFormat.getNumberInstance(Locale.forLanguageTag("tr-TR"));
        bicim.setMinimumFractionDigits(2);
        bicim.setMaximumFractionDigits(2);
        return bicim.format(sayi) + " TL";
    }
}
