package com.example.rezervisipolazak.Views;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.rezervisipolazak.R;
import com.example.rezervisipolazak.Utils.FlaskKonekcija;
import com.example.rezervisipolazak.Utils.Modeli.Route;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateRouteActivity extends AppCompatActivity {

    private EditText etAdminPolazak, etAdminDolaska, etAdminVremePolaska, etAdminVremeDolaska, etAdminCena, etAdminSlobodnaMesta;
    private Button btnAdminCreate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_route);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        etAdminPolazak = findViewById(R.id.etAdminPolazak);
        etAdminDolaska = findViewById(R.id.etAdminDolaska);
        etAdminVremePolaska = findViewById(R.id.etAdminVremePolaska);
        etAdminVremeDolaska = findViewById(R.id.etAdminVremeDolaska);
        etAdminCena = findViewById(R.id.etAdminCena);
        etAdminSlobodnaMesta = findViewById(R.id.etAdminSlobodnaMesta);
        btnAdminCreate = findViewById(R.id.btnAdminCreate);

        btnAdminCreate.setOnClickListener(v -> {
            String polazak = etAdminPolazak.getText().toString().trim();
            String dolazak = etAdminDolaska.getText().toString().trim();
            String vremePolazak = etAdminVremePolaska.getText().toString().trim();
            String vremeDolazak = etAdminVremeDolaska.getText().toString().trim();
            String cenaStr = etAdminCena.getText().toString().trim();
            String mestaStr = etAdminSlobodnaMesta.getText().toString().trim();

            if (polazak.isEmpty() || dolazak.isEmpty() || vremePolazak.isEmpty() || vremeDolazak.isEmpty() || cenaStr.isEmpty() || mestaStr.isEmpty()) {
                Toast.makeText(CreateRouteActivity.this, "Sva polja moraju biti popunjena", Toast.LENGTH_SHORT).show();
                return;
            }

            double cena = Double.parseDouble(cenaStr);
            int mesta = Integer.parseInt(mestaStr);

            Route newRoute = new Route();
            newRoute.setMestoPolaska(polazak);
            newRoute.setMestoDolaska(dolazak);
            newRoute.setVremePolaska(vremePolazak);
            newRoute.setVremeDolaska(vremeDolazak);
            newRoute.setCena(cena);
            newRoute.setSlobodnaMesta(mesta);

            FlaskKonekcija.getApiService().createRoute(newRoute).enqueue(new Callback<Route>() {
                @Override
                public void onResponse(Call<Route> call, Response<Route> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(CreateRouteActivity.this, "Relacija uspešno dodata!", Toast.LENGTH_SHORT).show();

                        etAdminPolazak.setText("");
                        etAdminDolaska.setText("");
                        etAdminVremePolaska.setText("");
                        etAdminVremeDolaska.setText("");
                        etAdminCena.setText("");
                        etAdminSlobodnaMesta.setText("");

                        Intent intent = new Intent(CreateRouteActivity.this, RouteListActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(CreateRouteActivity.this, "Greška prilikom dodavanja relacije", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Route> call, Throwable t) {
                    Toast.makeText(CreateRouteActivity.this, "Problem sa mrežom: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}