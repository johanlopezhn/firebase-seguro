package com.ejemplo.empleadosfirebase;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EmpleadoAdapter adapter;
    private EditText etBuscar;
    private FloatingActionButton fabAgregar;
    private ProgressBar progressBar;

    private DatabaseReference dbRef;
    private ValueEventListener listener;

    // Android 13+: el permiso POST_NOTIFICATIONS se pide en tiempo de ejecución.
    private final ActivityResultLauncher<String> permisoNotificaciones =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                CrashReporter.log("Permiso de notificaciones: " + (concedido ? "concedido" : "denegado"));
                if (!concedido) {
                    Toast.makeText(this, R.string.msg_notificaciones_denegadas, Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Sin sesión no se entra al CRUD.
        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        if (usuario == null) {
            irALogin();
            return;
        }
        setContentView(R.layout.activity_main);

        // Crashlytics: solo el uid (nunca correo ni contraseña).
        CrashReporter.identificarUsuario(usuario.getUid());
        CrashReporter.log("MainActivity abierta");

        pedirPermisoNotificaciones();
        FcmTokenHelper.guardarTokenActual(); // guarda el token en usuarios/{uid}

        recyclerView = findViewById(R.id.recyclerView);
        etBuscar = findViewById(R.id.etBuscar);
        fabAgregar = findViewById(R.id.fabAgregar);
        progressBar = findViewById(R.id.progressBar);

        adapter = new EmpleadoAdapter(empleado -> {
            Intent i = new Intent(MainActivity.this, AddEditEmpleadoActivity.class);
            i.putExtra("empleado", empleado);
            startActivity(i);
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        dbRef = FirebaseDatabase.getInstance().getReference("empleados");

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filtrar(s.toString());
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        fabAgregar.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, AddEditEmpleadoActivity.class);
            startActivity(i);
        });

        cargarEmpleados();
    }

    private void pedirPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void irALogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    private void cerrarSesion() {
        CrashReporter.log("Cierre de sesion");
        CrashReporter.limpiarUsuario();
        FirebaseAuth.getInstance().signOut();
        irALogin();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_logout) {
            cerrarSesion();
            return true;
        } else if (id == R.id.action_error_no_fatal) {
            CrashReporter.provocarErrorNoFatal();
            Toast.makeText(this, R.string.msg_error_no_fatal_registrado, Toast.LENGTH_LONG).show();
            return true;
        } else if (id == R.id.action_fallo_fatal) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.msg_confirmar_fallo)
                    .setPositiveButton(R.string.si, (d, w) -> CrashReporter.provocarFalloFatal())
                    .setNegativeButton(R.string.no, null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void cargarEmpleados() {
        progressBar.setVisibility(View.VISIBLE);
        listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                progressBar.setVisibility(View.GONE);
                List<Empleado> lista = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Empleado e = ds.getValue(Empleado.class);
                    if (e != null) {
                        if (e.getId() == null) e.setId(ds.getKey());
                        lista.add(e);
                    }
                }
                adapter.setLista(lista);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, getString(R.string.msg_error) + ": " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        };
        dbRef.addValueEventListener(listener);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (listener != null) dbRef.removeEventListener(listener);
    }
}