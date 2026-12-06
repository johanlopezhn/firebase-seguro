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
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnIrRegistro;
    private ProgressBar progressBar;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();

        // Si ya hay sesión se entra directo a la lista.
        if (auth.getCurrentUser() != null) {
            irAMain();
            return;
        }

        setContentView(R.layout.activity_login);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnIrRegistro = findViewById(R.id.btnIrRegistro);
        progressBar = findViewById(R.id.progressBar);

        btnLogin.setOnClickListener(v -> iniciarSesion());
        btnIrRegistro.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void iniciarSesion() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.msg_correo_invalido));
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError(getString(R.string.msg_password_requerida));
            return;
        }

        cargando(true);
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    cargando(false);
                    // Solo el uid va a Crashlytics, nunca el correo.
                    CrashReporter.identificarUsuario(result.getUser().getUid());
                    CrashReporter.log("Inicio de sesion correcto");
                    irAMain();
                })
                .addOnFailureListener(e -> {
                    cargando(false);
                    int msg = R.string.msg_login_error;
                    if (e instanceof FirebaseAuthInvalidUserException
                            || e instanceof FirebaseAuthInvalidCredentialsException) {
                        msg = R.string.msg_credenciales_incorrectas;
                    }
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                });
    }

    private void cargando(boolean si) {
        progressBar.setVisibility(si ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!si);
        btnIrRegistro.setEnabled(!si);
    }

    private void irAMain() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
