package com.example.bandly;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.bandly.databinding.ActivityRegisterBinding;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toggleKind.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                binding.tilNombre.setHint(checkedId == R.id.btnKindBanda
                        ? "Nombre de la banda"
                        : "Nombre o nombre artístico");
            }
        });

        binding.etPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                actualizarFortaleza(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnRegistro.setOnClickListener(v -> intentarRegistro());
        binding.tvIrLogin.setOnClickListener(v -> finish());
    }

    private void actualizarFortaleza(String password) {
        int puntuacion = puntuacionContrasena(password);
        View[] barras = {binding.bar1, binding.bar2, binding.bar3, binding.bar4};

        int colorActivo = ContextCompat.getColor(this, colorPorPuntuacion(puntuacion));
        int colorInactivo = ContextCompat.getColor(this, R.color.soft);

        for (int i = 0; i < barras.length; i++) {
            barras[i].setBackgroundColor(i < puntuacion ? colorActivo : colorInactivo);
        }

        String mensaje;
        if (password.isEmpty()) {
            mensaje = "Mínimo 8 caracteres. Usa letras, números o símbolos.";
        } else if (password.length() < 8) {
            mensaje = "Demasiado corta: mínimo 8 caracteres.";
        } else if (puntuacion <= 2) {
            mensaje = "Contraseña débil. Añade mayúsculas, números o símbolos.";
        } else if (puntuacion == 3) {
            mensaje = "Contraseña buena.";
        } else {
            mensaje = "Contraseña fuerte.";
        }
        binding.tvStrength.setText(mensaje);
    }

    private int colorPorPuntuacion(int puntuacion) {
        switch (puntuacion) {
            case 0:
            case 1:
                return R.color.strength_weak;
            case 2:
                return R.color.strength_medium;
            case 3:
                return R.color.strength_good;
            default:
                return R.color.strength_strong;
        }
    }

    private int puntuacionContrasena(String p) {
        if (p.isEmpty()) return 0;

        int puntos = 0;
        if (p.length() >= 8) puntos++;
        if (p.matches(".*[A-Z].*") && p.matches(".*[a-z].*")) puntos++;
        if (p.matches(".*\\d.*")) puntos++;
        if (p.matches(".*[^A-Za-z0-9].*")) puntos++;
        return puntos;
    }

    private void intentarRegistro() {
        String nombre = binding.etNombre.getText().toString().trim();
        String telefono = binding.etTelefono.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString();
        String confirmar = binding.etConfirmar.getText().toString();

        TextInputLayout[] campos = {
                binding.tilNombre, binding.tilTelefono, binding.tilEmail,
                binding.tilPassword, binding.tilConfirmar
        };
        for (TextInputLayout campo : campos) {
            campo.setError(null);
        }

        boolean valido = true;

        if (nombre.isEmpty()) {
            binding.tilNombre.setError("Introduce un nombre");
            valido = false;
        }
        if (telefono.length() < 6) {
            binding.tilTelefono.setError("Teléfono no válido");
            valido = false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError("Email no válido");
            valido = false;
        }
        if (password.length() < 8) {
            binding.tilPassword.setError("Mínimo 8 caracteres");
            valido = false;
        }
        if (!confirmar.equals(password)) {
            binding.tilConfirmar.setError("Las contraseñas no coinciden");
            valido = false;
        }
        if (!binding.cbConsentimiento.isChecked()) {
            Toast.makeText(this, "Debes aceptar el tratamiento de datos", Toast.LENGTH_SHORT).show();
            valido = false;
        }
        if (!valido) return;

        //Aqui va la parte del backend para meter datos en la base de datos
        boolean esBanda = binding.toggleKind.getCheckedButtonId() == R.id.btnKindBanda;

        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("EXTRA_NOMBRE", nombre);
        intent.putExtra("EXTRA_ES_BANDA", esBanda);
        startActivity(intent);
        finish();
    }
}
