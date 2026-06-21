package com.example.rezervisipolazak.Views;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.rezervisipolazak.R;
import com.example.rezervisipolazak.Utils.FlaskKonekcija;
import com.example.rezervisipolazak.Utils.Modeli.User;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etLoginEmail, etLoginPassword;
    private Button btnLogin;
    private TextView tvGoToRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etLoginEmail = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);

        tvGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        btnLogin.setOnClickListener(v -> {
            String email = etLoginEmail.getText().toString().trim();
            String lozinka = etLoginPassword.getText().toString().trim();

            if (email.isEmpty() || lozinka.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Molimo popunite sva polja", Toast.LENGTH_SHORT).show();
                return;
            }

            User loginUser = new User();
            loginUser.setEmail(email);
            loginUser.setPassword(lozinka);

            FlaskKonekcija.getApiService().loginUser(loginUser).enqueue(new Callback<User>() {
                @Override
                public void onResponse(Call<User> call, Response<User> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        User loggedInUser = response.body();

                        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putInt("userId", loggedInUser.getId());
                        editor.putString("userName", loggedInUser.getName());
                        editor.putString("userRole", loggedInUser.getRole());
                        editor.apply();

                        Toast.makeText(LoginActivity.this, "Uspešna prijava!", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(LoginActivity.this, RouteListActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Pogrešan email ili lozinka!", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<User> call, Throwable t) {
                    Toast.makeText(LoginActivity.this, "Greška u konekciji: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}