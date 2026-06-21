package com.example.rezervisipolazak.Views;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.example.rezervisipolazak.R;
import com.example.rezervisipolazak.Utils.FlaskKonekcija;
import com.example.rezervisipolazak.Utils.Modeli.Route;
import com.example.rezervisipolazak.Utils.Modeli.Ticket;
import com.example.rezervisipolazak.Utils.Adapteri.RouteAdapter;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyTicketsActivity extends AppCompatActivity {

    private RecyclerView rvMyTickets;
    private RouteAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_tickets);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        rvMyTickets = findViewById(R.id.rvMyTickets);
        adapter = new RouteAdapter(new ArrayList<>(), null);
        rvMyTickets.setAdapter(adapter);

        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        int userId = sharedPreferences.getInt("userId", -1);

        if (userId != -1) {
            ucitajMojeKarte(userId);
        }
    }

    private void ucitajMojeKarte(int userId) {
        FlaskKonekcija.getApiService().getUserTickets(userId).enqueue(new Callback<List<Ticket>>() {
            @Override
            public void onResponse(Call<List<Ticket>> call, Response<List<Ticket>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Route> mojeRelacije = new ArrayList<>();
                    for (Ticket ticket : response.body()) {
                        if (ticket.getRoute() != null) {
                            mojeRelacije.add(ticket.getRoute());
                        }
                    }
                    adapter.setRouteList(mojeRelacije);
                }
            }

            @Override
            public void onFailure(Call<List<Ticket>> call, Throwable t) {
                Toast.makeText(MyTicketsActivity.this, "Greška prilikom učitavanja karata", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}