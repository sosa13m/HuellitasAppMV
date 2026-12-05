package cl.santotomas.huellitasapp;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

import androidx.core.content.ContextCompat;

/** Utilidades visuales compartidas (emoji, colores y chips). */
public final class UiUtils {

    private UiUtils() {
    }

    public static String emojiEspecie(String especie) {
        if ("Perro".equals(especie)) return "🐶";
        if ("Gato".equals(especie)) return "🐱";
        return "🐾";
    }

    public static int colorAvatar(Context c, String especie) {
        int res;
        if ("Perro".equals(especie)) res = R.color.avatar_perro;
        else if ("Gato".equals(especie)) res = R.color.avatar_gato;
        else res = R.color.avatar_otro;
        return ContextCompat.getColor(c, res);
    }

    public static int colorEstado(Context c, String estado) {
        int res;
        if ("Disponible".equals(estado)) res = R.color.estado_disponible;
        else if ("En proceso".equals(estado)) res = R.color.estado_proceso;
        else if ("Adoptado".equals(estado)) res = R.color.estado_adoptado;
        else res = R.color.estado_default;
        return ContextCompat.getColor(c, res);
    }

    public static String textoEdad(int edad) {
        return edad == 1 ? "1 año" : edad + " años";
    }

    /** Fondo redondeado tipo "chip". */
    public static void pintarChip(View v, int color) {
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(50 * v.getResources().getDisplayMetrics().density);
        gd.setColor(color);
        v.setBackground(gd);
    }

    /** Fondo circular para el avatar. */
    public static void pintarCirculo(View v, int color) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(color);
        v.setBackground(gd);
    }
}
