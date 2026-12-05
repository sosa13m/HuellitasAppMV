package cl.santotomas.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.firestore.FirebaseFirestore;

/** DETALLE + ELIMINAR: muestra todos los campos de una mascota y permite borrarla. */
public class VerActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id_mascota";

    private FirebaseFirestore db;
    private String idMascota;
    private Mascota mascota;

    private TextView tvAvatar, tvNombre, tvEstadoChip, tvEspecie, tvEdad,
            tvVacunado, tvEstado, tvDescripcion;
    private View scroll;
    private CardView cardHero;
    private ProgressBar progress;
    private MaterialButton btnEditar, btnEliminar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver);

        db = FirebaseFirestore.getInstance();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvAvatar = findViewById(R.id.tv_avatar);
        tvNombre = findViewById(R.id.tv_nombre);
        tvEstadoChip = findViewById(R.id.tv_estado_chip);
        tvEspecie = findViewById(R.id.tv_especie);
        tvEdad = findViewById(R.id.tv_edad);
        tvVacunado = findViewById(R.id.tv_vacunado);
        tvEstado = findViewById(R.id.tv_estado);
        tvDescripcion = findViewById(R.id.tv_descripcion);
        scroll = findViewById(R.id.scroll);
        cardHero = findViewById(R.id.card_hero);
        progress = findViewById(R.id.progress);
        btnEditar = findViewById(R.id.btn_editar);
        btnEliminar = findViewById(R.id.btn_eliminar);

        // Recibimos el ID enviado desde ListarActivity
        idMascota = getIntent().getStringExtra(EXTRA_ID);
        if (idMascota == null) {
            Toast.makeText(this, "No se recibió la mascota", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ACTUALIZAR: se envía el ID a EditarActivity
        btnEditar.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditarActivity.class);
            intent.putExtra(EXTRA_ID, idMascota);
            startActivity(intent);
        });
        // ELIMINAR: pide confirmación con un AlertDialog
        btnEliminar.setOnClickListener(v -> confirmarEliminacion());

        cargarMascota();
    }

    /** Consulta el documento en Firestore por su ID. */
    private void cargarMascota() {
        db.collection(Mascota.COLECCION).document(idMascota)
                .get()
                .addOnSuccessListener(doc -> {
                    progress.setVisibility(View.GONE);
                    if (!doc.exists()) {
                        Toast.makeText(this, "La mascota ya no existe", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    mascota = doc.toObject(Mascota.class);
                    if (mascota == null) return;
                    mascota.setId(doc.getId());
                    mostrar(mascota);
                })
                .addOnFailureListener(e -> {
                    progress.setVisibility(View.GONE);
                    Toast.makeText(this, "Error al consultar: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void mostrar(Mascota m) {
        // Tarjeta principal con el color de la especie y avatar blanco
        cardHero.setCardBackgroundColor(UiUtils.colorAvatar(this, m.getEspecie()));
        tvAvatar.setText(UiUtils.emojiEspecie(m.getEspecie()));
        UiUtils.pintarCirculo(tvAvatar, ContextCompat.getColor(this, R.color.white));
        tvNombre.setText(m.getNombre());
        tvEstadoChip.setText(m.getEstado());
        UiUtils.pintarChip(tvEstadoChip, UiUtils.colorEstado(this, m.getEstado()));

        tvEspecie.setText(m.getEspecie());
        tvEdad.setText(UiUtils.textoEdad(m.getEdad()));
        tvVacunado.setText(m.isVacunado() ? "Sí 💉" : "No");
        tvEstado.setText(m.getEstado());
        tvDescripcion.setText(m.getDescripcion());

        scroll.setVisibility(View.VISIBLE);
        btnEditar.setEnabled(true);
        btnEliminar.setEnabled(true);
    }

    /** AlertDialog de confirmación antes de eliminar. */
    private void confirmarEliminacion() {
        String nombre = mascota != null ? mascota.getNombre() : "esta mascota";
        new MaterialAlertDialogBuilder(this)
                .setIcon(R.drawable.ic_delete)
                .setTitle("¿Eliminar a " + nombre + "?")
                .setMessage("Se borrará del registro del refugio. Esta acción no se puede deshacer.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar", (dialog, which) -> eliminar())
                .show();
    }

    /** ELIMINAR: delete() del documento por su ID. */
    private void eliminar() {
        btnEliminar.setEnabled(false);
        btnEditar.setEnabled(false);
        db.collection(Mascota.COLECCION).document(idMascota)
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Mascota eliminada", Toast.LENGTH_SHORT).show();
                    volverAlListado();
                })
                .addOnFailureListener(e -> {
                    btnEliminar.setEnabled(true);
                    btnEditar.setEnabled(true);
                    Toast.makeText(this, "Error al eliminar: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    /** Redirige a ListarActivity limpiando la pila de pantallas. */
    private void volverAlListado() {
        Intent intent = new Intent(this, ListarActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
