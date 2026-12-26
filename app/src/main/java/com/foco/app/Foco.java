package com.foco.app;
import android.app.*;
import android.app.admin.DevicePolicyManager;
import android.content.*;
import java.util.*;

class Foco {
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("foco", 0); }
    static Set<String> lista(Context c, String k) {
        return new HashSet<>(prefs(c).getStringSet(k, new HashSet<String>()));
    }
    static DevicePolicyManager dpm(Context c) { return c.getSystemService(DevicePolicyManager.class); }
    static ComponentName admin(Context c) { return new ComponentName(c, Admin.class); }
    static boolean dono(Context c) { return dpm(c).isDeviceOwnerApp(c.getPackageName()); }
    static boolean ativo(Context c) { return System.currentTimeMillis() < prefs(c).getLong("fim", 0); }

    static void aplicar(Context c, boolean ligar) {
        if (!dono(c)) return;
        dpm(c).setPackagesSuspended(admin(c), lista(c, "bloquear").toArray(new String[0]), ligar);
        for (String p : lista(c, "proteger")) dpm(c).setUninstallBlocked(admin(c), p, ligar);
    }
    static void iniciar(Context c, int segundos) {
        prefs(c).edit().putLong("fim", System.currentTimeMillis() + segundos * 1000L).putInt("dur", segundos).commit();
        aplicar(c, true);
        agendar(c);
    }
    static void agendar(Context c) {
        PendingIntent pi = PendingIntent.getBroadcast(c, 0, new Intent(c, Fim.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        c.getSystemService(AlarmManager.class)
         .setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, prefs(c).getLong("fim", 0), pi);
    }
    static void verificar(Context c) {
        if (ativo(c)) { aplicar(c, true); agendar(c); }
        else if (prefs(c).getLong("fim", 0) > 0) {
            aplicar(c, false);
            SharedPreferences s = prefs(c);
            s.edit().putLong("total", s.getLong("total", 0) + s.getInt("dur", 0))
             .putInt("qtd", s.getInt("qtd", 0) + 1).remove("fim").commit();
        }
    }
}
