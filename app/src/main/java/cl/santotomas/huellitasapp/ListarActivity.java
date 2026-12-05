package cl.santotomas.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/** LEER: pantalla principal con todas las mascotas en tiempo real. */
public class ListarActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private ListenerRegistration registro;   // listener en tiempo real

    private final List<Mascota> todas = new ArrayList<>();      // lo que llega de Firestore
    private final List<Mascota> mascotas = new ArrayList<>();   // lo que se muestra (filtrado)
    private MascotaAdapter adapter;

    private RecyclerView rv;
    private TextView tvContador;
    private View layoutVacio;
    private ProgressBar progress;
    private int filtroActual = R.id.chip_todos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listar);

        db = FirebaseFirestore.getInstance();

        tvContador = findViewById(R.id.tv_contador);
        layoutVacio = findViewById(R.id.layout_vacio);
        progress = findViewById(R.id.progress);

        rv = findViewById(R.id.rv_mascotas);
        rv.setLayoutManager(new LinearLayoutManager(this));

        // DETALLE: al presionar un item se envía el ID del documento con putExtra
        adapter = new MascotaAdapter(mascotas, mascota -> {
            Intent intent = new Intent(ListarActivity.this, VerActivity.class);
            intent.putExtra(VerActivity.EXTRA_ID, mascota.getId());
            startActivity(intent);
        });
        rv.setAdapter(adapter);

        // El botón Agregar se encoge al bajar y se expande al subir
        ExtendedFloatingActionButton fab = findViewById(R.id.fab_agregar);
        rv.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy > 6) fab.shrink();
                else if (dy < -6) fab.extend();
            }
        });

        // Filtros
        ChipGroup chips = findViewById(R.id.chip_group_filtros);
        chips.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            filtroActual = checkedIds.get(0);
            aplicarFiltro();
            rv.scheduleLayoutAnimation();
        });

        // Acceso para agregar nuevas mascotas
        fab.setOnClickListener(v ->
                startActivity(new Intent(ListarActivity.this, AgregarActivity.class)));
    }

    @Override
    protected void onStart() {
        super.onStart();
        // addSnapshotListener: se ejecuta cada vez que cambia la colección en la nube
        registro = db.collection(Mascota.COLECCION)
                .orderBy("nombre")
                .addSnapshotListener((value, error) -> {
                    progress.setVisibility(View.GONE);

                    if (error != null) {
                        Toast.makeText(this, "Error al cargar: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (value == null) return;

                    todas.clear();
                    for (QueryDocumentSnapshot doc : value) {
                        Mascota m = doc.toObject(Mascota.class);
                        m.setId(doc.getId());   // guardamos el ID del documento
                        todas.add(m);
                    }
                    aplicarFiltro();
                });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (registro != null) {
            registro.remove();   // evitamos fugas de memoria
            registro = null;
        }
    }

    private void aplicarFiltro() {
        mascotas.clear();
        for (Mascota m : todas) {
            if (filtroActual == R.id.chip_perros && !"Perro".equals(m.getEspecie())) continue;
            if (filtroActual == R.id.chip_gatos && !"Gato".equals(m.getEspecie())) continue;
            if (filtroActual == R.id.chip_disponibles && !"Disponible".equals(m.getEstado())) continue;
            mascotas.add(m);
        }
        adapter.notifyDataSetChanged();

        // Resumen en el encabezado: total · disponibles · adoptadas
        int total = todas.size(), disponibles = 0, adoptadas = 0;
        for (Mascota m : todas) {
            if ("Disponible".equals(m.getEstado())) disponibles++;
            else if ("Adoptado".equals(m.getEstado())) adoptadas++;
        }
        tvContador.setText((total == 1 ? "1 mascota" : total + " mascotas")
                + "  ·  " + disponibles + " disponibles  ·  " + adoptadas + " adoptadas");
        layoutVacio.setVisibility(mascotas.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
