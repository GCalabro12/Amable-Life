package club.practicaintegral.equilibra;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

/** 2.64: lo que comparten la web, los widgets y sus botones. */
final class WidgetStore {
    private static final String PREFS = "widgets_amable";
    private static final String K_SNAPSHOT = "snapshot";
    private static final String K_PENDIENTES = "pendientes";
    private static final String K_OFFSET = "dia_offset";
    private static final String K_HOY = "snapshot_hoy";
    private static final String K_FLIP = "layout_flip";

    private WidgetStore() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String snapshot(Context c) {
        return prefs(c).getString(K_SNAPSHOT, "");
    }

    static JSONObject snapshotJson(Context c) {
        try {
            String s = snapshot(c);
            return s == null || s.isEmpty() ? null : new JSONObject(s);
        } catch (Exception e) {
            return null;
        }
    }

    static void guardarSnapshot(Context c, String json) {
        // 2.67: si cambia el día de la foto (o es la primera de esta versión), volver a «Hoy».
        // Así no queda un desfase viejo de días arrastrado de antes.
        String hoy = "";
        try {
            hoy = new JSONObject(json).optString("hoy", "");
        } catch (Exception ignored) {}
        String antes = prefs(c).getString(K_HOY, "");
        SharedPreferences.Editor ed = prefs(c).edit().putString(K_SNAPSHOT, json);
        if (!hoy.isEmpty() && !hoy.equals(antes)) {
            ed.putInt(K_OFFSET, 0);
            ed.putString(K_HOY, hoy);
        }
        ed.apply();
    }

    static int offset(Context c) {
        return prefs(c).getInt(K_OFFSET, 0);
    }

    static void offset(Context c, int value) {
        prefs(c).edit().putInt(K_OFFSET, value).apply();
    }

    static boolean flip(Context c) {
        return prefs(c).getBoolean(K_FLIP, false);
    }

    static void flip(Context c, boolean value) {
        prefs(c).edit().putBoolean(K_FLIP, value).apply();
    }

    static synchronized JSONArray pendientes(Context c) {
        try {
            return new JSONArray(prefs(c).getString(K_PENDIENTES, "[]"));
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    static synchronized void agregarPendiente(Context c, JSONObject o) {
        JSONArray a = pendientes(c);
        a.put(o);
        prefs(c).edit().putString(K_PENDIENTES, a.toString()).apply();
    }

    /** Devuelve las acciones pendientes y las vacía (la web las aplica al abrir o volver a la app). */
    static synchronized String tomarPendientes(Context c) {
        String s = prefs(c).getString(K_PENDIENTES, "[]");
        prefs(c).edit().putString(K_PENDIENTES, "[]").apply();
        return s;
    }
}
