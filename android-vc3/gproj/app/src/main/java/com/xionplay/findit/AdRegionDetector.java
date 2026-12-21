package com.xionplay.findit;

import android.content.Context;
import android.telephony.TelephonyManager;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class AdRegionDetector {
    private static final Set<String> CIS_COUNTRIES = new HashSet<>(Arrays.asList(
            "RU", "BY", "KZ", "UZ", "AM", "AZ", "GE", "KG", "MD", "TJ", "TM"
    ));

    private AdRegionDetector() {}

    public static boolean isYandexRegion(Context ctx) {
        String iso = getCountryIso(ctx);
        return CIS_COUNTRIES.contains(iso);
    }

    public static String getCountryIso(Context ctx) {
        try {
            TelephonyManager tm = (TelephonyManager) ctx.getSystemService(Context.TELEPHONY_SERVICE);
            if (tm != null) {
                String sim = tm.getSimCountryIso();
                if (sim != null && sim.trim().length() == 2) {
                    return sim.trim().toUpperCase(Locale.US);
                }
                String net = tm.getNetworkCountryIso();
                if (net != null && net.trim().length() == 2) {
                    return net.trim().toUpperCase(Locale.US);
                }
            }
        } catch (Exception ignored) {}
        String loc = Locale.getDefault().getCountry();
        return loc == null ? "" : loc.trim().toUpperCase(Locale.US);
    }
}
