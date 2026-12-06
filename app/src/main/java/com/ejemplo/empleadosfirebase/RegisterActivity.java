package com.ejemplo.empleadosfirebase;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

public class RegisterActivity extends AppCompatActivity {

    private EditText etEmail, etPassword, etConfirmar;
    private Button btnRegistrar, btnVolver;
    private ProgressBar progressBar;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        auth = FirebaseAuth.getInstance();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmar = findViewById(R.id.etConfirmar);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        btnVolver = findViewById(R.id.btnVolver);
        progressBar = findViewById(R.id.progressBar);

        btnRegistrar.setOnClickListener(v -> registrar());
        btnVolver.setOnClickListener(v -> finish());
    }

    private void registrar() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmar = etConfirmar.getText().toString();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.msg_correo_invalido));
            return;
        }
        if (password.length() < 6) {
            etPassword.setError(getString(R.string.msg_password_corta));
            return;
        }
        if (!password.equals(confirmar)) {
            etConfirmar.setError(getString(R.string.msg_password_no_coincide));
            return;
        }

        cargando(true);
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    cargando(false);
                    CrashReporter.identificarUsuario(result.getUser().getUid());
                    CrashReporter.log("Registro de usuario correcto");
                    Toast.makeText(this, R.string.msg_registro_ok, Toast.LENGTH_SHORT).show();
                    Intent i = new Intent(this, MainActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finish();
                })
                .addOnFailureListener(e -> {
                    cargando(false);
                    int msg = R.string.msg_registro_error;
                    if (e instanceof FirebaseAuthUserCollisionException) msg = R.string.msg_correo_en_uso;
                    else if (e instanceof FirebaseAuthWeakPasswordException) msg = R.string.msg_password_corta;
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                });
    }

    private void cargando(boolean si) {
        progressBar.setVisibility(si ? View.VISIBLE : View.GONE);
        btnRegistrar.setEnabled(!si);
        btnVolver.setEnabled(!si);
    }
}
