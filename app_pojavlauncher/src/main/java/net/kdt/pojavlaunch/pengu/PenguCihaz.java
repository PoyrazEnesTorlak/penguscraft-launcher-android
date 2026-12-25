package net.kdt.pojavlaunch.pengu;

import android.app.ActivityManager;
import android.content.Context;

import net.kdt.pojavlaunch.Architecture;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Telefonun gucune gore performans seviyesi. Cozunurluk, goruntu ayarlari, bellek ve ana ekran
 * animasyonlari buna gore secilir; oyuncu Ayarlar > Performans'tan elle de degistirebilir.
 */
public final class PenguCihaz {
    /** 2-3 GB RAM'li ya da 32 bit telefonlar (Redmi 9A/A1 gibi) */
    public static final int COK_HAFIF = 0;
    /** 4 GB RAM'li ya da 4 cekirdekli telefonlar */
    public static final int HAFIF = 1;
    public static final int NORMAL = 2;

    /** LauncherPreferences.DEFAULT_PREF anahtari: "oto", "hizli" veya "kaliteli" */
    public static final String PREF_MOD = "pengu_performans";

    private PenguCihaz() {}

    /** Donanimin seviyesi (oyuncunun secimine bakmaz). */
    public static int donanim(Context ctx) {
        int ram = Tools.getTotalDeviceMemory(ctx); // cekirdek payi dusulmus: 3 GB telefon ~2800 gosterir
        ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
        if (Architecture.is32BitsDevice() || ram <= 3100 || (am != null && am.isLowRamDevice())) return COK_HAFIF;
        if (ram <= 4200 || Runtime.getRuntime().availableProcessors() <= 4) return HAFIF;
        return NORMAL;
    }

    public static String mod() {
        return LauncherPreferences.DEFAULT_PREF.getString(PREF_MOD, "oto");
    }

    /** Gecerli seviye: oyuncu elle sectiyse o, yoksa donanima gore. */
    public static int seviye(Context ctx) {
        switch (mod()) {
            case "hizli": return COK_HAFIF;
            case "kaliteli": return NORMAL;
            default: return donanim(ctx);
        }
    }

    /** Oyunun cizilecegi kisa kenar (piksel). Ekran kucultulmus goruntuyu buyutup gosterir. */
    public static int hedefKenar(int seviye) {
        if ("hizli".equals(mod())) return 400;
        switch (seviye) {
            case COK_HAFIF: return 480;
            case HAFIF: return 540;
            default: return 720;
        }
    }

    /** options.txt'de seviyeye gore degisen ayarlar. */
    static Map<String, String> goruntuAyarlari(int seviye) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("renderDistance", "hizli".equals(mod()) ? "2" : seviye == COK_HAFIF ? "3" : seviye == HAFIF ? "4" : "6");
        m.put("simulationDistance", "5"); // oyunun izin verdigi en dusuk deger
        m.put("entityDistanceScaling", seviye == NORMAL ? "0.75" : "0.5");
        return m;
    }
}
