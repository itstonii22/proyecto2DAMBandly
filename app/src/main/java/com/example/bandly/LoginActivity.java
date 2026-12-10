package com.example.bandly;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bandly.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnLogin.setOnClickListener(v -> intentarLogin());
        binding.tvIrRegistro.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void intentarLogin() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString();

        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);

        boolean valido = true;

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError("Email no válido");
            valido = false;
        }
        if (password.isEmpty()) {
            binding.tilPassword.setError("Introduce tu contraseña");
            valido = false;
        }
        if (!valido) return;

        //Aqui va la parte del backend para meter datos en la base de datos
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("EXTRA_NOMBRE", email);
        startActivity(intent);
        finish();
    }
}
