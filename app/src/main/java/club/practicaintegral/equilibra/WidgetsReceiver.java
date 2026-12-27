package club.practicaintegral.equilibra;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** 2.64: botones de los widgets: cambiar de día, pausar/seguir Focus, marcar hecha, abrir la app y el reloj de fases. */
public class WidgetsReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        String action = intent.getAction();
        if (Widgets.TIC.equals(action)) {
            Widgets.actualizarTodo(context);
            return;
        }
        if (!Widgets.ACCION.equals(action)) return;
        String accion = intent.getStringExtra(Widgets.E_ACCION);
        if (accion == null) return;
        try {
            switch (accion) {
                case "dia":
                    WidgetStore.offset(context, WidgetStore.offset(context) + intent.getIntExtra(Widgets.E_DELTA, 0));
                    Widgets.actualizarTodo(context);
                    break;
                case "hoy":
                    WidgetStore.offset(context, 0);
                    Widgets.actualizarTodo(context);
                    break;
                case "abrir": {
                    Intent m = new Intent(context, MainActivity.class);
                    m.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    context.startActivity(m);
                    break;
                }
                case "pausa":
                    Widgets.pausarDesdeWidget(context);
                    break;
                case "reanudar":
                    Widgets.reanudarDesdeWidget(context);
                    break;
                case "hechaFocus":
                    Widgets.hechaFocusDesdeWidget(context);
                    break;
                case "hechoEvento":
                    Widgets.hechoEventoDesdeWidget(context, intent.getStringExtra(Widgets.E_ID),
                            intent.getStringExtra(Widgets.E_K), intent.getBooleanExtra(Widgets.E_HECHO, true));
                    break;
                case "hechoLista":
                    Widgets.hechoListaDesdeWidget(context, intent.getStringExtra(Widgets.E_ITEM));
                    break;
            }
        } catch (RuntimeException ignored) {}
    }
}
