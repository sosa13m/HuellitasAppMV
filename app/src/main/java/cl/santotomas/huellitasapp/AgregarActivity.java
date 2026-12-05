package cl.santotomas.huellitasapp;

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

/** CREAR: formulario para registrar una nueva mascota en Firestore. */
public class AgregarActivity extends AppCompatActivity {

    private FirebaseFirestore db;

    private TextInputLayout tilNombre, tilEspecie, tilEdad, tilEstado, tilDescripcion;
    private TextInputEditText etNombre, etEdad, etDescripcion;
    private MaterialAutoCompleteTextView actvEspecie, actvEstado;
    private MaterialSwitch swVacunado;
    private MaterialButton btnGuardar;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar);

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

        String[] especies = getResources().getStringArray(R.array.especies);
        String[] estados = getResources().getStringArray(R.array.estados);
        actvEspecie.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, especies));
        actvEstado.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, estados));
        actvEstado.setText(estados[0], false);   // "Disponible" por defecto

        btnGuardar.setOnClickListener(v -> guardar());
    }

    private void guardar() {
        String nombre = texto(etNombre);
        String especie = actvEspecie.getText().toString().trim();
        String edadTxt = texto(etEdad);
        String estado = actvEstado.getText().toString().trim();
        String descripcion = texto(etDescripcion);
        boolean vacunado = swVacunado.isChecked();

        // ---- Validación de campos obligatorios ----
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

        // ---- Registro en Firestore (add genera el ID automáticamente) ----
        setCargando(true);
        Mascota mascota = new Mascota(nombre, especie, edad, vacunado, estado, descripcion);

        db.collection(Mascota.COLECCION)
                .add(mascota)
                .addOnSuccessListener(ref -> {
                    Toast.makeText(this, "🐾 " + nombre + " fue registrada con éxito",
                            Toast.LENGTH_SHORT).show();
                    finish();   // vuelve al listado
                })
                .addOnFailureListener(e -> {
                    setCargando(false);
                    Toast.makeText(this, "Error al registrar: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void setCargando(boolean cargando) {
        progress.setVisibility(cargando ? View.VISIBLE : View.GONE);
        btnGuardar.setEnabled(!cargando);
    }

    private String texto(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
