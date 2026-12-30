package club.practicaintegral.equilibra;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * 2.64: widgets de pantalla de inicio de Amable Calendar.
 *
 * «Hoy»: tareas y prácticas del día (con flechas de día y lista deslizable). Mientras hay un bloque
 * de Focus activo, el mismo widget se transforma en Focus: actividad, cuenta atrás, barra de fases,
 * frase y botones Pausa / Hecha.
 * «Próximas acciones»: la lista GTD de próximas acciones pendientes.
 *
 * La web manda una foto de los datos (WidgetStore) y deja las pulsaciones en una cola que se aplica
 * al abrir o volver a la app. El widget pinta y actualiza de forma optimista mientras tanto.
 */
final class Widgets {
    static final String ACCION = "club.practicaintegral.equilibra.WIDGET_ACCION";
    static final String TIC = "club.practicaintegral.equilibra.WIDGET_TIC";
    static final String E_ACCION = "w_accion";
    static final String E_ID = "w_id";
    static final String E_K = "w_k";
    static final String E_HECHO = "w_hecho";
    static final String E_DELTA = "w_delta";
    static final String E_ITEM = "w_item";
    static final String E_LISTA = "w_lista";

    private static final int R_TEMPLATE_HOY = 7001;
    private static final int R_TEMPLATE_LISTA = 7002;
    private static final int R_ALARMA = 7003;
    private static final int R_DIA_ANT = 7101;
    private static final int R_DIA_SIG = 7102;
    private static final int R_HOY = 7103;
    private static final int R_PAUSA = 7104;
    private static final int R_HECHA = 7105;
    private static final int R_MAS = 7106;

    private static final String[] CLAVES_FASE = {"calentando", "profundo", "cierre"};
    private static final int[] COLORES_FASE = {0xFFFFD166, 0xFF7BE0B8, 0xFFC9B8FF};
    private static final int TINTA = 0xFF2B2530;
    private static final int SUAVE = 0xFF8C8094;
    private static final int APAGADO = 0x99FFFFFF;

    private Widgets() {}

    /* ------------------------------------------------------------------ entrada de datos */

    private static PendingIntent pi(Context c, int req, Intent i) {
        i.setClass(c, WidgetsReceiver.class);
        i.setAction(ACCION);
        return PendingIntent.getBroadcast(c, req, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent piPlantilla(Context c, int req) {
        Intent i = new Intent(c, WidgetsReceiver.class);
        i.setAction(ACCION);
        return PendingIntent.getBroadcast(c, req, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE);
    }

    private static String t(String idioma, String es, String en) {
        return "en".equals(idioma) ? en : es;
    }

    private static String claveDia(int offset) {
        // 2.67: fecha local real con java.time (sin Calendar ni SimpleDateFormat); sumar días es exacto.
        return LocalDate.now().plusDays(offset).toString();
    }

    private static String tituloDia(String clave, String idioma, boolean esHoy) {
        try {
            // 2.67 (Gustavo): fecha corta con el mes en tres letras: «lun 28 dic» / «Mon 28 Dec».
            LocalDate d = LocalDate.parse(clave);
            boolean en = "en".equals(idioma);
            String[] dias = en
                    ? new String[]{"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"}
                    : new String[]{"dom", "lun", "mar", "mié", "jue", "vie", "sáb"};
            String[] meses = en
                    ? new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"}
                    : new String[]{"ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic"};
            return dias[d.getDayOfWeek().getValue() % 7] + " " + d.getDayOfMonth() + " " + meses[d.getMonthValue() - 1];
        } catch (Exception e) {
            return clave;
        }
    }

    private static String plural(String idioma, int n, String esUno, String esVarios, String enUno, String enVarios) {
        if ("en".equals(idioma)) return n + " " + (n == 1 ? enUno : enVarios);
        return n + " " + (n == 1 ? esUno : esVarios);
    }

    static boolean esFocus(JSONObject snap) {
        if (snap == null) return false;
        JSONObject f = snap.optJSONObject("focus");
        if (f == null) return false;
        if (f.optBoolean("pausa")) return true;
        return f.optLong("fin", 0L) > System.currentTimeMillis();
    }

    static void actualizarTodo(Context c) {
        if (c == null) return;
        try {
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            boolean hay = false;
            ComponentName hoy = new ComponentName(c, HoyWidgetProvider.class);
            int[] ids = m.getAppWidgetIds(hoy);
            if (ids != null && ids.length > 0) {
                actualizarHoy(c, m, ids);
                hay = true;
            }
            ComponentName lista = new ComponentName(c, ListaWidgetProvider.class);
            int[] ids2 = m.getAppWidgetIds(lista);
            if (ids2 != null && ids2.length > 0) {
                actualizarLista(c, m, ids2, false);
                hay = true;
            }
            ComponentName listaMini = new ComponentName(c, ListaMiniWidgetProvider.class);
            int[] ids3 = m.getAppWidgetIds(listaMini);
            if (ids3 != null && ids3.length > 0) {
                actualizarLista(c, m, ids3, true);
                hay = true;
            }
            if (hay) programarAlarma(c);
            else cancelarAlarma(c);
        } catch (RuntimeException ignored) {}
    }

    private static void actualizarHoy(Context c, AppWidgetManager m, int[] ids) {
        JSONObject snap = WidgetStore.snapshotJson(c);
        if (esFocus(snap)) {
            m.updateAppWidget(ids, construirFocus(c, snap));
        } else {
            m.updateAppWidget(ids, construirHoy(c, snap));
            try {
                m.notifyAppWidgetViewDataChanged(ids, R.id.hoy_lista);
            } catch (RuntimeException ignored) {}
            // 2.70: además, actualización parcial solo de la cabecera (sin tocar la lista).
            try {
                RemoteViews cab = cabeceraParcial(c, snap);
                if (cab != null) m.partiallyUpdateAppWidget(ids, cab);
            } catch (RuntimeException ignored) {}
        }
    }

    /**
     * 2.69: reenvía SOLO la cabecera (sin notify de la lista). En algunos launchers el notify
     * posterior a updateAppWidget deja la cabecera con la fecha vieja; este último update, ya sin
     * notify, fija la fecha y el contador del día que toca.
     */
    static void actualizarCabecera(Context c) {
        if (c == null) return;
        try {
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            int[] ids = m.getAppWidgetIds(new ComponentName(c, HoyWidgetProvider.class));
            if (ids == null || ids.length == 0) return;
            JSONObject snap = WidgetStore.snapshotJson(c);
            if (esFocus(snap)) {
                m.updateAppWidget(ids, construirFocus(c, snap));
            } else {
                m.updateAppWidget(ids, construirHoy(c, snap));
                try {
                    RemoteViews cab = cabeceraParcial(c, snap);
                    if (cab != null) m.partiallyUpdateAppWidget(ids, cab);
                } catch (RuntimeException ignored) {}
            }
        } catch (RuntimeException ignored) {}
    }

    private static void actualizarLista(Context c, AppWidgetManager m, int[] ids, boolean mini) {
        m.updateAppWidget(ids, construirLista(c, WidgetStore.snapshotJson(c), mini));
        try {
            m.notifyAppWidgetViewDataChanged(ids, R.id.lista_lista);
        } catch (RuntimeException ignored) {}
    }

    /* ------------------------------------------------------------------ widget «Hoy» */

    private static RemoteViews construirHoy(Context c, JSONObject snap) {
        // 2.66: el fondo de «Hoy» cambia con el momento del día: mañana (6–11), día (12–19) y noche (20–5).
        RemoteViews rv = new RemoteViews(c.getPackageName(), layoutHoy(c));
        String idioma = snap != null ? snap.optString("idioma", "es") : "es";
        int off = WidgetStore.offset(c);
        boolean esHoy = off == 0;
        String k = claveDia(off);
        JSONArray items = null;
        boolean tieneDia = false;
        if (snap != null) {
            JSONObject dias = snap.optJSONObject("dias");
            if (dias != null) {
                tieneDia = dias.has(k);
                items = dias.optJSONArray(k);
            }
        }
        rv.setTextViewText(R.id.hoy_fecha, tituloDia(k, idioma, esHoy));
        rv.setTextViewText(R.id.hoy_hoy, t(idioma, "Hoy", "Today"));
        rv.setViewVisibility(R.id.hoy_hoy, View.VISIBLE);
        rv.setOnClickPendingIntent(R.id.hoy_ant, pi(c, R_DIA_ANT, new Intent().putExtra(E_ACCION, "dia_ant")));
        rv.setOnClickPendingIntent(R.id.hoy_sig, pi(c, R_DIA_SIG, new Intent().putExtra(E_ACCION, "dia_sig")));
        rv.setOnClickPendingIntent(R.id.hoy_hoy, pi(c, R_HOY, new Intent().putExtra(E_ACCION, "hoy")));

        String sub = "";
        if (snap == null) {
            sub = t(idioma, "Aún no hay datos de la app", "No app data yet");
            rv.setTextViewText(R.id.hoy_vacio, t(idioma,
                    "Abre Amable Calendar para cargar tus tareas del día.",
                    "Open Amable Calendar to load your tasks for the day."));
            rv.setViewVisibility(R.id.hoy_lista, View.GONE);
            rv.setViewVisibility(R.id.hoy_vacio, View.VISIBLE);
        } else {
            sub = subtituloHoy(idioma, items);
            rv.setTextViewText(R.id.hoy_vacio, !tieneDia
                    ? t(idioma, "No hay datos de este día. Abre Amable Calendar para actualizarlos.",
                        "No data for this day. Open Amable Calendar to refresh it.")
                    : t(idioma, "No tienes nada para este día", "Nothing scheduled for this day"));
            rv.setViewVisibility(R.id.hoy_lista, View.VISIBLE);
            rv.setEmptyView(R.id.hoy_lista, R.id.hoy_vacio);
            rv.setRemoteAdapter(R.id.hoy_lista, new Intent(c, HoyWidgetService.class));
            rv.setPendingIntentTemplate(R.id.hoy_lista, piPlantilla(c, R_TEMPLATE_HOY));
        }
        rv.setTextViewText(R.id.hoy_sub, sub);
        rv.setTextViewText(R.id.hoy_pie, t(idioma, "↕ Desliza para ver más", "↕ Swipe up for more"));
        return rv;
    }

    /** 2.70: mismo layout que toca por hora y flip, para que la actualización parcial coincida. */
    private static int layoutHoy(Context c) {
        int hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        boolean flip = WidgetStore.flip(c);
        if (hora >= 6 && hora < 12) return flip ? R.layout.widget_hoy_manana_alt : R.layout.widget_hoy_manana;
        if (hora >= 12 && hora < 20) return flip ? R.layout.widget_hoy_alt : R.layout.widget_hoy;
        return flip ? R.layout.widget_hoy_noche_alt : R.layout.widget_hoy_noche;
    }

    private static String subtituloHoy(String idioma, JSONArray items) {
        int nTareas = 0, nPracticas = 0;
        if (items != null) {
            for (int i = 0; i < items.length(); i++) {
                JSONObject it = items.optJSONObject(i);
                if (it == null || it.optBoolean("ok")) continue;
                if ("habito".equals(it.optString("tipo"))) nPracticas++; else nTareas++;
            }
        }
        if (nTareas + nPracticas == 0) return t(idioma, "Sin pendientes", "Nothing pending");
        return plural(idioma, nTareas, "tarea", "tareas", "task", "tasks") + " · "
                + plural(idioma, nPracticas, "práctica", "prácticas", "practice", "practices");
    }

    /** 2.70: RemoteViews mínimo con fecha, contador y botón Hoy; se aplica con partiallyUpdateAppWidget. */
    private static RemoteViews cabeceraParcial(Context c, JSONObject snap) {
        if (snap == null || esFocus(snap)) return null;
        RemoteViews rv = new RemoteViews(c.getPackageName(), layoutHoy(c));
        String idioma = snap.optString("idioma", "es");
        int off = WidgetStore.offset(c);
        String k = claveDia(off);
        JSONObject dias = snap.optJSONObject("dias");
        JSONArray items = dias != null ? dias.optJSONArray(k) : null;
        rv.setTextViewText(R.id.hoy_fecha, tituloDia(k, idioma, off == 0));
        rv.setTextViewText(R.id.hoy_sub, subtituloHoy(idioma, items));
        rv.setTextViewText(R.id.hoy_hoy, t(idioma, "Hoy", "Today"));
        rv.setViewVisibility(R.id.hoy_hoy, View.VISIBLE);
        rv.setTextViewText(R.id.hoy_pie, t(idioma, "↕ Desliza para ver más", "↕ Swipe up for more"));
        return rv;
    }

    /* ------------------------------------------------------------------ modo Focus del widget «Hoy» */

    private static RemoteViews construirFocus(Context c, JSONObject snap) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_focus);
        String idioma = snap != null ? snap.optString("idioma", "es") : "es";
        JSONObject f = snap != null ? snap.optJSONObject("focus") : null;
        if (f == null) f = new JSONObject();
        long ahora = System.currentTimeMillis();
        long durMs = Math.max(1L, f.optLong("dur", 90L) * 60000L);
        boolean pausa = f.optBoolean("pausa", false);
        long fin = f.optLong("fin", 0L);
        long restante = Math.max(0L, f.optLong("restante", 0L));
        long elapsed;
        if (pausa) elapsed = Math.max(0L, Math.min(durMs, durMs - restante));
        else elapsed = Math.max(0L, Math.min(durMs, durMs - Math.max(0L, fin - ahora)));
        int fase = elapsed < durMs / 6 ? 0 : (elapsed < durMs * 5 / 6 ? 1 : 2);

        JSONObject fases = f.optJSONObject("fases");
        JSONObject fj = fases != null ? fases.optJSONObject(CLAVES_FASE[fase]) : null;
        String nombre = fj != null ? fj.optString("n", "") : "";
        String frase = fj != null ? fj.optString("m", "") : "";
        String[] fallbackN = {"Entrada", "Túnel", "Fatiga"};
        String[] fallbackM = {
                "Al principio hay fricción y cuesta arrancar. Si tu mente se escapa, vuelve al foco sin forzar.",
                "Una sola tarea; todo lo demás puede esperar. No cambies a otra hasta terminar esta.",
                "Es normal que llegue el cansancio. Baja el ritmo y empieza a cerrar; el descanso ya llega."};
        String[] fallbackNEn = {"Entry", "Tunnel", "Fatigue"};
        String[] fallbackMEn = {
                "At first there's friction and it's hard to get going. If your mind wanders, return to your focus without forcing it.",
                "One task only; everything else can wait. Don't switch to another one until you finish the first.",
                "It's normal for tiredness to kick in. Slow down and start wrapping up; the break is coming soon."};
        if (nombre.isEmpty()) nombre = "en".equals(idioma) ? fallbackNEn[fase] : fallbackN[fase];
        if (frase.isEmpty()) frase = "en".equals(idioma) ? fallbackMEn[fase] : fallbackM[fase];

        String[] fallbackBarra = "en".equals(idioma)
                ? new String[]{"Entry", "Tunnel", "Fatigue"}
                : new String[]{"Entrada", "Túnel", "Fatiga"};
        JSONArray barra = f.optJSONArray("barra");
        String[] labels = new String[3];
        for (int i = 0; i < 3; i++) {
            labels[i] = barra != null && barra.length() > i ? barra.optString(i, fallbackBarra[i]) : fallbackBarra[i];
        }
        int[] idsLab = {R.id.foco_lab1, R.id.foco_lab2, R.id.foco_lab3};
        for (int i = 0; i < 3; i++) {
            rv.setTextViewText(idsLab[i], (i == fase ? "● " : "") + labels[i]);
            rv.setTextColor(idsLab[i], i == fase ? COLORES_FASE[i] : APAGADO);
        }

        String tarea = f.optString("tarea", "");
        JSONArray tareas = f.optJSONArray("tareas");
        int pendientes = 0;
        if (tareas != null) {
            for (int i = 0; i < tareas.length(); i++) {
                JSONObject it = tareas.optJSONObject(i);
                if (it != null && !it.optBoolean("ok")) pendientes++;
            }
        }
        if (tarea.isEmpty()) {
            tarea = pendientes > 0 ? t(idioma, "Tarea en curso", "Current task")
                    : (tareas != null && tareas.length() > 0
                    ? t(idioma, "Todas las tareas del bloque hechas", "All tasks in this block are done")
                    : t(idioma, "Sin tarea en este bloque", "No task in this block"));
        }
        rv.setTextViewText(R.id.foco_tarea, tarea);

        String estado = pausa
                ? t(idioma, "En pausa · ", "Paused · ") + labels[fase]
                : nombre;
        rv.setTextViewText(R.id.foco_estado, estado);
        rv.setTextViewText(R.id.foco_frase, frase);
        rv.setTextViewText(R.id.foco_hecha_btn, t(idioma, "✓ Hecha", "✓ Done"));
        rv.setTextViewText(R.id.foco_pausa_btn, pausa ? t(idioma, "▶ Seguir", "▶ Resume") : t(idioma, "Ⅱ Pausa", "Ⅱ Pause"));
        rv.setViewVisibility(R.id.foco_hecha_btn, pendientes > 0 && !tarea.isEmpty() ? View.VISIBLE : View.GONE);
        rv.setOnClickPendingIntent(R.id.foco_pausa_btn, pi(c, R_PAUSA,
                new Intent().putExtra(E_ACCION, pausa ? "reanudar" : "pausa")));
        rv.setOnClickPendingIntent(R.id.foco_hecha_btn, pi(c, R_HECHA, new Intent().putExtra(E_ACCION, "hechaFocus")));

        if (pausa) {
            rv.setViewVisibility(R.id.foco_crono, View.GONE);
            rv.setViewVisibility(R.id.foco_pausa_txt, View.VISIBLE);
            rv.setTextViewText(R.id.foco_pausa_txt, mmss(restante));
        } else {
            rv.setViewVisibility(R.id.foco_crono, View.VISIBLE);
            rv.setViewVisibility(R.id.foco_pausa_txt, View.GONE);
            long base = SystemClock.elapsedRealtime() + Math.max(0L, fin - ahora);
            rv.setChronometer(R.id.foco_crono, base, "%s", true);
            rv.setChronometerCountDown(R.id.foco_crono, true);
        }
        return rv;
    }

    private static String mmss(long ms) {
        long s = Math.max(0L, ms / 1000L);
        return String.format(Locale.US, "%d:%02d", s / 60L, s % 60L);
    }

    /* ------------------------------------------------------------------ widget «Próximas acciones» */

    private static RemoteViews construirLista(Context c, JSONObject snap, boolean mini) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), mini ? R.layout.widget_lista_mini : R.layout.widget_lista);
        String idioma = snap != null ? snap.optString("idioma", "es") : "es";
        String nombre = snap != null ? snap.optString("listaNombre", "") : "";
        if (nombre == null || nombre.isEmpty()) nombre = t(idioma, "Próximas acciones", "Next actions");
        if (!mini) {
            rv.setTextViewText(R.id.lista_marca, "AMABLE CALENDAR");
            rv.setTextViewText(R.id.lista_pie, t(idioma, "↕ Desliza para ver más", "↕ Swipe up for more"));
        }
        rv.setTextViewText(R.id.lista_titulo, nombre);
        JSONArray arr = snap != null ? snap.optJSONArray("proximas") : null;
        int n = 0, total = arr != null ? arr.length() : 0;
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                JSONObject it = arr.optJSONObject(i);
                if (it != null && !it.optBoolean("ok")) n++;
            }
        }
        rv.setTextViewText(R.id.lista_cuenta, snap == null
                ? t(idioma, "Abre Amable Calendar para cargar la lista", "Open Amable Calendar to load the list")
                : (total > 0 && n == 0 ? t(idioma, "✓ Todo hecho", "✓ All done")
                    : (n == 1 ? t(idioma, "1 acción pendiente", "1 pending action")
                              : t(idioma, n + " acciones pendientes", n + " pending actions"))));
        rv.setOnClickPendingIntent(R.id.lista_mas, pi(c, R_MAS, new Intent().putExtra(E_ACCION, "abrir")));
        if (snap == null) {
            rv.setTextViewText(R.id.lista_vacio, t(idioma, "Abre Amable Calendar para cargar la lista.", "Open Amable Calendar to load the list."));
            rv.setViewVisibility(R.id.lista_lista, View.GONE);
            rv.setViewVisibility(R.id.lista_vacio, View.VISIBLE);
        } else {
            rv.setTextViewText(R.id.lista_vacio, mini
                    ? t(idioma, "No hay próximas acciones", "No next actions")
                    : t(idioma, "No tienes próximas acciones pendientes", "No pending next actions"));
            rv.setViewVisibility(R.id.lista_lista, View.VISIBLE);
            rv.setEmptyView(R.id.lista_lista, R.id.lista_vacio);
            rv.setRemoteAdapter(R.id.lista_lista, new Intent(c, ListaWidgetService.class));
            rv.setPendingIntentTemplate(R.id.lista_lista, piPlantilla(c, R_TEMPLATE_LISTA));
        }
        return rv;
    }

    /* ------------------------------------------------------------------ acciones de los botones */

    private static JSONObject pendiente(String tipo) throws Exception {
        return new JSONObject().put("tipo", tipo);
    }

    static void pausarDesdeWidget(Context c) {
        try {
            JSONObject s = WidgetStore.snapshotJson(c);
            if (s == null) return;
            JSONObject f = s.optJSONObject("focus");
            if (f == null || f.optBoolean("pausa")) return;
            long restante = Math.max(0L, f.optLong("fin", 0L) - System.currentTimeMillis());
            f.put("pausa", true);
            f.put("restante", restante);
            WidgetStore.guardarSnapshot(c, s.toString());
            WidgetStore.agregarPendiente(c, pendiente("pausa").put("pausa", true));
            actualizarTodo(c);
        } catch (Exception ignored) {}
    }

    static void reanudarDesdeWidget(Context c) {
        try {
            JSONObject s = WidgetStore.snapshotJson(c);
            if (s == null) return;
            JSONObject f = s.optJSONObject("focus");
            if (f == null || !f.optBoolean("pausa")) return;
            long restante = Math.max(0L, f.optLong("restante", 0L));
            f.put("pausa", false);
            f.put("fin", System.currentTimeMillis() + restante);
            f.put("restante", 0L);
            WidgetStore.guardarSnapshot(c, s.toString());
            WidgetStore.agregarPendiente(c, pendiente("pausa").put("pausa", false));
            actualizarTodo(c);
        } catch (Exception ignored) {}
    }

    static void hechaFocusDesdeWidget(Context c) {
        try {
            JSONObject s = WidgetStore.snapshotJson(c);
            if (s == null) return;
            JSONObject f = s.optJSONObject("focus");
            if (f == null) return;
            JSONArray ts = f.optJSONArray("tareas");
            if (ts == null) return;
            int actual = -1;
            for (int i = 0; i < ts.length(); i++) {
                JSONObject it = ts.optJSONObject(i);
                if (it != null && !it.optBoolean("ok")) {
                    actual = i;
                    break;
                }
            }
            if (actual < 0) return;
            JSONObject done = ts.getJSONObject(actual);
            String titulo = done.optString("t", "");
            String accionId = done.optString("accionId", "");
            done.put("ok", true);
            int siguiente = -1;
            for (int i = 0; i < ts.length(); i++) {
                JSONObject it = ts.optJSONObject(i);
                if (it != null && !it.optBoolean("ok")) {
                    siguiente = i;
                    break;
                }
            }
            if (siguiente >= 0) {
                JSONObject nx = ts.getJSONObject(siguiente);
                f.put("tarea", nx.optString("t", ""));
                f.put("accionId", nx.optString("accionId", ""));
                f.put("indice", siguiente);
            } else {
                f.put("tarea", "");
                f.put("accionId", "");
                f.put("indice", -1);
            }
            WidgetStore.guardarSnapshot(c, s.toString());
            WidgetStore.agregarPendiente(c, pendiente("hecha").put("accionId", accionId).put("titulo", titulo));
            actualizarTodo(c);
        } catch (Exception ignored) {}
    }

    static void hechoEventoDesdeWidget(Context c, String id, String k, boolean hecho) {
        if (id == null || id.isEmpty() || k == null || k.isEmpty()) return;
        try {
            JSONObject s = WidgetStore.snapshotJson(c);
            if (s == null) return;
            JSONObject dias = s.optJSONObject("dias");
            JSONArray arr = dias != null ? dias.optJSONArray(k) : null;
            if (arr == null) return;
            boolean cambio = false;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject it = arr.optJSONObject(i);
                if (it != null && id.equals(it.optString("id"))) {
                    it.put("ok", hecho);
                    cambio = true;
                    break;
                }
            }
            if (!cambio) return;
            WidgetStore.guardarSnapshot(c, s.toString());
            WidgetStore.agregarPendiente(c, pendiente("hechoEvento").put("id", id).put("k", k).put("hecho", hecho));
            actualizarTodo(c);
        } catch (Exception ignored) {}
    }

    static void hechoListaDesdeWidget(Context c, String itemId, boolean hecho) {
        if (itemId == null || itemId.isEmpty()) return;
        try {
            JSONObject s = WidgetStore.snapshotJson(c);
            if (s == null) return;
            JSONArray arr = s.optJSONArray("proximas");
            if (arr == null) return;
            int pos = -1;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject it = arr.optJSONObject(i);
                if (it != null && itemId.equals(it.optString("id"))) {
                    pos = i;
                    break;
                }
            }
            if (pos < 0) return;
            // 2.71 (Gustavo): la tarea sigue en la lista, con su tilde si está hecha; otro toque la desmarca.
            arr.getJSONObject(pos).put("ok", hecho);
            WidgetStore.guardarSnapshot(c, s.toString());
            String listaId = s.optString("listaId", "");
            WidgetStore.agregarPendiente(c, pendiente("hechoLista").put("itemId", itemId).put("listaId", listaId).put("hecho", hecho));
            actualizarTodo(c);
        } catch (Exception ignored) {}
    }

    /* ------------------------------------------------------------------ reloj del widget */

    static void programarAlarma(Context c) {
        try {
            long ahora = System.currentTimeMillis();
            Calendar med = Calendar.getInstance();
            med.set(Calendar.HOUR_OF_DAY, 0);
            med.set(Calendar.MINUTE, 0);
            med.set(Calendar.SECOND, 5);
            med.set(Calendar.MILLISECOND, 0);
            med.add(Calendar.DAY_OF_YEAR, 1);
            long trigger = med.getTimeInMillis();
            // 2.66: también se actualiza al cambiar de fondo (06:00, 12:00 y 20:00).
            for (int h : new int[]{6, 12, 20}) {
                Calendar cm = Calendar.getInstance();
                cm.set(Calendar.HOUR_OF_DAY, h);
                cm.set(Calendar.MINUTE, 0);
                cm.set(Calendar.SECOND, 5);
                cm.set(Calendar.MILLISECOND, 0);
                if (cm.getTimeInMillis() <= ahora + 1000L) cm.add(Calendar.DAY_OF_YEAR, 1);
                if (cm.getTimeInMillis() < trigger) trigger = cm.getTimeInMillis();
            }
            JSONObject snap = WidgetStore.snapshotJson(c);
            if (esFocus(snap)) {
                JSONObject f = snap.optJSONObject("focus");
                boolean pausa = f != null && f.optBoolean("pausa");
                long fin = f != null ? f.optLong("fin", 0L) : 0L;
                if (!pausa && fin > ahora) {
                    long dur = Math.max(1L, f.optLong("dur", 90L) * 60000L);
                    long inicio = fin - dur;
                    long b1 = inicio + dur / 6;
                    long b2 = inicio + dur * 5 / 6;
                    long[] candidatos = {b1, b2, fin};
                    for (long x : candidatos) {
                        if (x > ahora + 500L && x < trigger) trigger = x;
                    }
                }
            }
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            Intent i = new Intent(c, WidgetsReceiver.class);
            i.setAction(TIC);
            PendingIntent p = PendingIntent.getBroadcast(c, R_ALARMA, i,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            try {
                if (Build.VERSION.SDK_INT >= 31) {
                    if (am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, p);
                    else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, p);
                } else {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, p);
                }
            } catch (RuntimeException e) {
                am.set(AlarmManager.RTC_WAKEUP, trigger, p);
            }
        } catch (RuntimeException ignored) {}
    }

    private static void cancelarAlarma(Context c) {
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            Intent i = new Intent(c, WidgetsReceiver.class);
            i.setAction(TIC);
            PendingIntent p = PendingIntent.getBroadcast(c, R_ALARMA, i,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            am.cancel(p);
            p.cancel();
        } catch (RuntimeException ignored) {}
    }
}
