package club.practicaintegral.equilibra;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.view.View;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;

import org.json.JSONArray;
import org.json.JSONObject;

/** 2.64: lista desplazable del widget «Hoy». */
public class HoyWidgetService extends RemoteViewsService {
    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new HoyFactory(getApplicationContext());
    }

    static class HoyFactory implements RemoteViewsFactory {
        private final Context ctx;
        private JSONArray items = new JSONArray();
        private String k = "";
        private String idioma = "es";

        HoyFactory(Context c) {
            this.ctx = c;
        }

        private void cargar() {
            items = new JSONArray();
            try {
                k = claveDia(WidgetStore.offset(ctx));
                JSONObject s = WidgetStore.snapshotJson(ctx);
                if (s == null) return;
                idioma = s.optString("idioma", "es");
                JSONObject dias = s.optJSONObject("dias");
                JSONArray a = dias != null ? dias.optJSONArray(k) : null;
                if (a != null) items = a;
            } catch (Exception ignored) {}
        }

        private static String claveDia(int offset) {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(java.util.Calendar.HOUR_OF_DAY, 12);
            cal.add(java.util.Calendar.DAY_OF_YEAR, offset);
            return new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(cal.getTime());
        }

        @Override public void onCreate() {}
        @Override public void onDataSetChanged() { cargar(); }
        @Override public void onDestroy() { items = new JSONArray(); }
        @Override public int getCount() { return items.length(); }
        @Override public int getViewTypeCount() { return 1; }
        @Override public long getItemId(int position) {
            JSONObject it = items.optJSONObject(position);
            return it != null ? (it.optString("id", "") + "@" + k).hashCode() : position;
        }
        @Override public boolean hasStableIds() { return true; }

        @Override
        public RemoteViews getViewAt(int position) {
            JSONObject it = items.optJSONObject(position);
            if (it == null) return null;
            RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_hoy_fila);
            boolean ok = it.optBoolean("ok");
            boolean habito = "habito".equals(it.optString("tipo"));
            String id = it.optString("id", "");
            String titulo = it.optString("t", "");
            String hora = it.optString("hora", "");
            rv.setTextViewText(R.id.hoy_titulo, titulo);
            rv.setTextViewText(R.id.hoy_check, ok ? "✓" : "○");
            rv.setTextColor(R.id.hoy_check, ok ? 0xFF2E9E6B : 0xFF7D7285);
            rv.setTextColor(R.id.hoy_titulo, ok ? 0xFFA69CAB : 0xFF2B2530);
            try {
                rv.setInt(R.id.hoy_titulo, "setPaintFlags",
                        Paint.ANTI_ALIAS_FLAG | (ok ? Paint.STRIKE_THRU_TEXT_FLAG : 0));
            } catch (Exception ignored) {}
            try {
                rv.setTextColor(R.id.hoy_punto, android.graphics.Color.parseColor(it.optString("color", "#8B5CF6")));
            } catch (Exception ignored) {
                rv.setTextColor(R.id.hoy_punto, 0xFF8B5CF6);
            }
            String sub = hora;
            if (habito) sub = sub + (sub.isEmpty() ? "" : " · ") + ("en".equals(idioma) ? "Practice" : "Práctica");
            rv.setTextViewText(R.id.hoy_sub, sub);

            // Tocar la fila abre la app; la casilla marca/desmarca la tarea o práctica.
            Intent abrir = new Intent();
            abrir.putExtra(Widgets.E_ACCION, "abrir");
            abrir.putExtra(Widgets.E_K, k);
            rv.setOnClickFillInIntent(R.id.hoy_fila, abrir);
            Intent chk = new Intent();
            chk.putExtra(Widgets.E_ACCION, "hechoEvento");
            chk.putExtra(Widgets.E_ID, id);
            chk.putExtra(Widgets.E_K, k);
            chk.putExtra(Widgets.E_HECHO, !ok);
            rv.setOnClickFillInIntent(R.id.hoy_check, chk);
            return rv;
        }

        @Override
        public RemoteViews getLoadingView() { return null; }
    }
}
