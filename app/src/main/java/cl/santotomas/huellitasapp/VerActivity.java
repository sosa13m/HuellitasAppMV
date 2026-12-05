package cl.santotomas.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;

/** DETALLE: recibe el ID por Intent, consulta Firestore y muestra todos los campos. */
public class VerActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id_mascota";

    private FirebaseFirestore db;
    private String idMascota;
    private Mascota mascota;

    private TextView tvAvatar, tvNombre, tvEstadoChip, tvEspecie, tvEdad,
            tvVacunado, tvEstado, tvDescripcion;
    private View scroll;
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
        // Sprint 6: Eliminar con AlertDialog
        btnEliminar.setOnClickListener(v ->
                Toast.makeText(this, "Eliminar: próximamente", Toast.LENGTH_SHORT).show());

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
        tvAvatar.setText(UiUtils.emojiEspecie(m.getEspecie()));
        UiUtils.pintarCirculo(tvAvatar, UiUtils.colorAvatar(this, m.getEspecie()));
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
}
