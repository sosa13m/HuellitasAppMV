package cl.santotomas.huellitasapp;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Pantalla principal.
 * Sprint 1: solo comprueba que Firebase/Firestore quedó configurado.
 * Sprint 2: aquí irá el listado en tiempo real.
 */
public class ListarActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listar);

        // Si google-services.json y las dependencias están bien, esto no falla
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        TextView tvContador = findViewById(R.id.tv_contador);
        tvContador.setText(db != null ? "Firestore conectado ✅" : "Sin conexión");
    }
}
