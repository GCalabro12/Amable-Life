package club.practicaintegral.equilibra;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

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
                case "dia_ant":
                    WidgetStore.offset(context, WidgetStore.offset(context) - 1);
                    refrescarDia(context);
                    break;
                case "dia_sig":
                    WidgetStore.offset(context, WidgetStore.offset(context) + 1);
                    refrescarDia(context);
                    break;
                case "dia":
                    WidgetStore.offset(context, WidgetStore.offset(context) + intent.getIntExtra(Widgets.E_DELTA, 0));
                    refrescarDia(context);
                    break;
                case "hoy":
                    WidgetStore.offset(context, 0);
                    refrescarDia(context);
                    break;
                case "abrir": {
                    Intent m = new Intent(context, MainActivity.class);
                    m.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    String lid = intent.getStringExtra(Widgets.E_LISTA);
                    String iid = intent.getStringExtra(Widgets.E_ITEM);
                    if (lid != null) m.putExtra(Widgets.E_LISTA, lid);
                    if (iid != null) m.putExtra(Widgets.E_ITEM, iid);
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
                    Widgets.hechoListaDesdeWidget(context, intent.getStringExtra(Widgets.E_ITEM),
                            intent.getBooleanExtra(Widgets.E_HECHO, true));
                    break;
            }
        } catch (RuntimeException ignored) {}
    }

    /** 2.69: actualiza lista y cabecera; después reenvía solo la cabecera, sin notify, para que quede la fecha nueva. */
    private static void refrescarDia(Context context) {
        // 2.69: alterna entre dos layouts idénticos para forzar al launcher a repintar la cabecera.
        WidgetStore.flip(context, !WidgetStore.flip(context));
        Widgets.actualizarTodo(context);
        final Context app = context.getApplicationContext();
        Handler h = new Handler(Looper.getMainLooper());
        h.postDelayed(() -> {
            try {
                Widgets.actualizarCabecera(app);
            } catch (RuntimeException ignored) {}
        }, 250L);
        h.postDelayed(() -> {
            try {
                Widgets.actualizarCabecera(app);
            } catch (RuntimeException ignored) {}
        }, 900L);
    }
}
