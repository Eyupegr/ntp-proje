package okul;

import java.math.BigDecimal;
import java.time.YearMonth;

final class MaliIsler {
    private final Okul okul;
    private final Oturum oturum;

    MaliIsler(Okul okul, Oturum oturum) {
        this.okul = okul;
        this.oturum = oturum;
    }

    void maasAta(String kod, BigDecimal tutar) {
        oturum.yetki(oturum.rektor());
        okul.calisan(kod).maasAta(tutar);
    }

    void hesapDuzenle(String kod, BigDecimal ucret, BigDecimal odenen) {
        oturum.yetki(oturum.mali());
        okul.ogrenci(kod).hesapDuzenle(ucret, odenen);
    }

    void ode(String kod, BigDecimal tutar) {
        oturum.yetki(oturum.mali() || oturum.aile());
        Ogrenci ogrenci = oturum.ogrenci(kod);
        OkulHatasi.gerekli(tutar.signum() > 0, "Ödeme sıfırdan büyük olmalı.");
        ogrenci.hesapDuzenle(ogrenci.ucret(), ogrenci.odenen().add(tutar));
    }

    KantinGeliri gelirGir(String kod, YearMonth ay, BigDecimal gelir) {
        oturum.yetki(oturum.mali() || kod.equals(oturum.kod()));
        okul.bul(kod, Rol.KANTINCI);
        KantinGeliri kayit = new KantinGeliri(kod, ay, gelir);
        for (int i = 0; i < okul.gelirler.size(); i++) {
            KantinGeliri eski = okul.gelirler.get(i);
            if (eski.kantinci().equals(kod) && eski.ay().equals(ay)) {
                okul.gelirler.set(i, kayit);
                return kayit;
            }
        }
        okul.gelirler.add(kayit);
        return kayit;
    }
}
