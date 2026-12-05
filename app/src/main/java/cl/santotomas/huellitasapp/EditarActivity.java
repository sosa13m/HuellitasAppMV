package cl.santotomas.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/** ACTUALIZAR: carga los datos actuales y guarda los cambios con update(). */
public class EditarActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String idMascota;

    private TextInputLayout tilNombre, tilEspecie, tilEdad, tilEstado, tilDescripcion;
    private TextInputEditText etNombre, etEdad, etDescripcion;
    private MaterialAutoCompleteTextView actvEspecie, actvEstado;
    private MaterialSwitch swVacunado;
    private MaterialButton btnGuardar;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar);

        db = FirebaseFirestore.getInstance();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tilNombre = findViewById(R.id.til_nombre);
        tilEspecie = findViewById(R.id.til_especie);
        tilEdad = findViewById(R.id.til_edad);
        tilEstado = findViewById(R.id.til_estado);
        tilDescripcion = findViewById(R.id.til_descripcion);
        etNombre = findViewById(R.id.et_nombre);
        etEdad = findViewById(R.id.et_edad);
        etDescripcion = findViewById(R.id.et_descripcion);
        actvEspecie = findViewById(R.id.actv_especie);
        actvEstado = findViewById(R.id.actv_estado);
        swVacunado = findViewById(R.id.sw_vacunado);
        btnGuardar = findViewById(R.id.btn_guardar);
        progress = findViewById(R.id.progress);

        actvEspecie.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,
                getResources().getStringArray(R.array.especies)));
        actvEstado.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,
                getResources().getStringArray(R.array.estados)));

        // Recibimos el ID del documento vía Intent
        idMascota = getIntent().getStringExtra(VerActivity.EXTRA_ID);
        if (idMascota == null) {
            Toast.makeText(this, "No se recibió la mascota", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnGuardar.setEnabled(false);   // se habilita cuando cargan los datos
        btnGuardar.setOnClickListener(v -> guardarCambios());

        cargarDatos();
    }

    /** Carga los datos actuales en el formulario. */
    private void cargarDatos() {
        progress.setVisibility(View.VISIBLE);
        db.collection(Mascota.COLECCION).document(idMascota)
                .get()
                .addOnSuccessListener(doc -> {
                    progress.setVisibility(View.GONE);
                    Mascota m = doc.toObject(Mascota.class);
                    if (!doc.exists() || m == null) {
                        Toast.makeText(this, "La mascota ya no existe", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    etNombre.setText(m.getNombre());
                    actvEspecie.setText(m.getEspecie(), false);
                    etEdad.setText(String.valueOf(m.getEdad()));
                    swVacunado.setChecked(m.isVacunado());
                    actvEstado.setText(m.getEstado(), false);
                    etDescripcion.setText(m.getDescripcion());
                    btnGuardar.setEnabled(true);
                })
                .addOnFailureListener(e -> {
                    progress.setVisibility(View.GONE);
                    Toast.makeText(this, "Error al cargar: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void guardarCambios() {
        String nombre = texto(etNombre);
        String especie = actvEspecie.getText().toString().trim();
        String edadTxt = texto(etEdad);
        String estado = actvEstado.getText().toString().trim();
        String descripcion = texto(etDescripcion);
        boolean vacunado = swVacunado.isChecked();

        // ---- Validación ----
        boolean ok = true;
        tilNombre.setError(null);
        tilEspecie.setError(null);
        tilEdad.setError(null);
        tilEstado.setError(null);
        tilDescripcion.setError(null);

        if (nombre.isEmpty()) {
            tilNombre.setError("Ingresa el nombre");
            ok = false;
        }
        if (especie.isEmpty()) {
            tilEspecie.setError("Selecciona la especie");
            ok = false;
        }
        int edad = -1;
        if (edadTxt.isEmpty()) {
            tilEdad.setError("Ingresa la edad");
            ok = false;
        } else {
            try {
                edad = Integer.parseInt(edadTxt);
            } catch (NumberFormatException e) {
                tilEdad.setError("Edad inválida");
                ok = false;
            }
        }
        if (estado.isEmpty()) {
            tilEstado.setError("Selecciona el estado");
            ok = false;
        }
        if (descripcion.isEmpty()) {
            tilDescripcion.setError("Ingresa una descripción");
            ok = false;
        }
        if (!ok) return;

        // ---- update() con los campos modificados ----
        Map<String, Object> cambios = new HashMap<>();
        cambios.put("nombre", nombre);
        cambios.put("especie", especie);
        cambios.put("edad", edad);
        cambios.put("vacunado", vacunado);
        cambios.put("estado", estado);
        cambios.put("descripcion", descripcion);

        progress.setVisibility(View.VISIBLE);
        btnGuardar.setEnabled(false);

        db.collection(Mascota.COLECCION).document(idMascota)
                .update(cambios)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Cambios guardados ✅", Toast.LENGTH_SHORT).show();
                    volverAlListado();
                })
                .addOnFailureListener(e -> {
                    progress.setVisibility(View.GONE);
                    btnGuardar.setEnabled(true);
                    Toast.makeText(this, "Error al actualizar: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    /** Retorna al listado limpiando la pila (Ver/Editar). */
    private void volverAlListado() {
        Intent intent = new Intent(this, ListarActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private String texto(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
