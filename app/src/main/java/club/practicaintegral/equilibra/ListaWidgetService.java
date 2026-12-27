package club.practicaintegral.equilibra;

import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;

import org.json.JSONArray;
import org.json.JSONObject;

/** 2.64: lista desplazable del widget «Próximas acciones». */
public class ListaWidgetService extends RemoteViewsService {
    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new ListaFactory(getApplicationContext());
    }

    static class ListaFactory implements RemoteViewsFactory {
        private final Context ctx;
        private JSONArray items = new JSONArray();
        private String idioma = "es";
        private String listaId = "";

        ListaFactory(Context c) {
            this.ctx = c;
        }

        private void cargar() {
            items = new JSONArray();
            try {
                JSONObject s = WidgetStore.snapshotJson(ctx);
                if (s == null) return;
                idioma = s.optString("idioma", "es");
                listaId = s.optString("listaId", "");
                JSONArray a = s.optJSONArray("proximas");
                if (a != null) items = a;
            } catch (Exception ignored) {}
        }

        @Override public void onCreate() {}
        @Override public void onDataSetChanged() { cargar(); }
        @Override public void onDestroy() { items = new JSONArray(); }
        @Override public int getCount() { return items.length(); }
        @Override public int getViewTypeCount() { return 1; }
        @Override public long getItemId(int position) {
            JSONObject it = items.optJSONObject(position);
            return it != null ? it.optString("id", "").hashCode() : position;
        }
        @Override public boolean hasStableIds() { return true; }
        @Override public RemoteViews getLoadingView() { return null; }

        @Override
        public RemoteViews getViewAt(int position) {
            JSONObject it = items.optJSONObject(position);
            if (it == null) return null;
            RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_lista_fila);
            String id = it.optString("id", "");
            rv.setTextViewText(R.id.lista_titulo_fila, it.optString("t", ""));
            try {
                rv.setTextColor(R.id.lista_punto, android.graphics.Color.parseColor(it.optString("color", "#8B5CF6")));
            } catch (Exception ignored) {
                rv.setTextColor(R.id.lista_punto, 0xFF8B5CF6);
            }

            Intent abrir = new Intent();
            abrir.putExtra(Widgets.E_ACCION, "abrir");
            rv.setOnClickFillInIntent(R.id.lista_fila, abrir);
            Intent chk = new Intent();
            chk.putExtra(Widgets.E_ACCION, "hechoLista");
            chk.putExtra(Widgets.E_ITEM, id);
            rv.setOnClickFillInIntent(R.id.lista_check, chk);
            return rv;
        }
    }
}
