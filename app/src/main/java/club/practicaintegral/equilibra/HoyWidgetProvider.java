package club.practicaintegral.equilibra;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;

/** 2.64: widget «Hoy» (tareas del día y, mientras hay Focus, la pantalla de Focus en miniatura). */
public class HoyWidgetProvider extends AppWidgetProvider {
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
