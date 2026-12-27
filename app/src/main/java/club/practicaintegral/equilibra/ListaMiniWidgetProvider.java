package club.practicaintegral.equilibra;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;

/** 2.65: versión compacta (3 de ancho × 2 de alto) del widget de próximas acciones. */
public class ListaMiniWidgetProvider extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        Widgets.actualizarTodo(context);
    }

    @Override
    public void onEnabled(Context context) {
        Widgets.actualizarTodo(context);
    }

    @Override
    public void onDisabled(Context context) {
        Widgets.actualizarTodo(context);
    }
}
