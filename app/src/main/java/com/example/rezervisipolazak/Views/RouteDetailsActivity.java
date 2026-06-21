package com.example.rezervisipolazak.Views;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.rezervisipolazak.R;
import com.example.rezervisipolazak.Utils.FlaskKonekcija;
import com.example.rezervisipolazak.Utils.Modeli.Ticket;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RouteDetailsActivity extends AppCompatActivity {

    private TextView tvDetailsMesta, tvDetailsPolazak, tvDetailsDolazak, tvDetailsSlobodnaMesta, tvDetailsCena;
    private Button btnBookTicket;
    private int routeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_route_details);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        tvDetailsMesta = findViewById(R.id.tvDetailsMesta);
        tvDetailsPolazak = findViewById(R.id.tvDetailsPolazak);
        tvDetailsDolazak = findViewById(R.id.tvDetailsDolazak);
        tvDetailsSlobodnaMesta = findViewById(R.id.tvDetailsSlobodnaMesta);
        tvDetailsCena = findViewById(R.id.tvDetailsCena);
        btnBookTicket = findViewById(R.id.btnBookTicket);

        Intent intent = getIntent();
        routeId = intent.getIntExtra("route_id", -1);
        String polazak = intent.getStringExtra("mesto_polaska");
        String dolazak = intent.getStringExtra("mesto_dolaska");
        String vremePolaska = intent.getStringExtra("vreme_polaska");
        String vremeDolaska = intent.getStringExtra("vreme_dolaska");
        double cena = intent.getDoubleExtra("cena", 0.0);
        int slobodnaMesta = intent.getIntExtra("slobodna_mesta", 0);

        tvDetailsMesta.setText(polazak + " ➔ " + dolazak);
        tvDetailsPolazak.setText("Vreme polaska: " + vremePolaska);
        tvDetailsDolazak.setText("Vreme dolaska: " + vremeDolaska);
        tvDetailsSlobodnaMesta.setText("Dostupno mesta: " + slobodnaMesta);
        tvDetailsCena.setText(String.format("Cena: %.2f RSD", cena));

        btnBookTicket.setOnClickListener(v -> {
            SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
            int userId = sharedPreferences.getInt("userId", -1);

            if (userId == -1) {
                Toast.makeText(RouteDetailsActivity.this, "Morate se ulogovati da biste kupili kartu", Toast.LENGTH_LONG).show();
                Intent loginIntent = new Intent(RouteDetailsActivity.this, LoginActivity.class);
                startActivity(loginIntent);
            } else {
                if (slobodnaMesta <= 0) {
                    Toast.makeText(RouteDetailsActivity.this, "Nema više slobodnih mesta na ovoj liniji", Toast.LENGTH_SHORT).show();
                    return;
                }
                kupiKartuPrekoServera(userId, routeId);
            }
        });
    }

    private void kupiKartuPrekoServera(int userId, int routeId) {
        Ticket ticketRequest = new Ticket(userId, routeId);

        FlaskKonekcija.getApiService().buyTicket(ticketRequest).enqueue(new Callback<Ticket>() {
            @Override
            public void onResponse(Call<Ticket> call, Response<Ticket> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(RouteDetailsActivity.this, "Uspešno ste kupili kartu!", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(RouteDetailsActivity.this, MyTicketsActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(RouteDetailsActivity.this, "Greška prilikom kupovine karte", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Ticket> call, Throwable t) {
                Toast.makeText(RouteDetailsActivity.this, "Server nije dostupan", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}