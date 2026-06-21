package com.example.rezervisipolazak.Views;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.example.rezervisipolazak.R;
import com.example.rezervisipolazak.Utils.FlaskKonekcija;
import com.example.rezervisipolazak.Utils.Modeli.Route;
import android.util.Log;
import com.example.rezervisipolazak.Utils.Adapteri.RouteAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RouteListActivity extends AppCompatActivity implements RouteAdapter.OnItemClickListener {

    private RecyclerView rvRoutes;
    private RouteAdapter routeAdapter;
    private EditText etSearch;
    private FloatingActionButton fabCreateRoute;
    private int userId;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_route_list);

        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = sharedPreferences.getInt("userId", -1);
        String userName = sharedPreferences.getString("userName", "Gost");
        userRole = sharedPreferences.getString("userRole", "user");

        if (getSupportActionBar() != null) {
            if (userId != -1) {
                getSupportActionBar().setTitle("Zdravo, " + userName);
            } else {
                getSupportActionBar().setTitle("Pogledajte polaske");
            }
        }

        etSearch = findViewById(R.id.etSearch);
        rvRoutes = findViewById(R.id.rvRoutes);
        fabCreateRoute = findViewById(R.id.fabCreateRoute);

        if (userId != -1 && "admin".equals(userRole)) {
            fabCreateRoute.setVisibility(View.VISIBLE);
        } else {
            fabCreateRoute.setVisibility(View.GONE);
        }

        fabCreateRoute.setOnClickListener(v -> {
            Intent intent = new Intent(RouteListActivity.this, CreateRouteActivity.class);
            startActivity(intent);
        });

        routeAdapter = new RouteAdapter(new ArrayList<>(), this);
        rvRoutes.setAdapter(routeAdapter);
        loadRoutes();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().trim().isEmpty()) {
                    loadRoutes();
                } else {
                    searchRoutesFromServer(s.toString().trim());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadRoutes() {
        FlaskKonekcija.getApiService().getAllRoutes().enqueue(new Callback<List<Route>>() {
            @Override
            public void onResponse(Call<List<Route>> call, Response<List<Route>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    routeAdapter.setRouteList(response.body());
                } else {
                    Toast.makeText(RouteListActivity.this, "Greška pri osvežavanju linija", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Route>> call, Throwable t) {
                Log.e("API_ERROR", t.getMessage() != null ? t.getMessage() : "Unknown error");
                Toast.makeText(RouteListActivity.this, "Server nije dostupan", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void searchRoutesFromServer(String query) {
        FlaskKonekcija.getApiService().searchRoutes(query).enqueue(new Callback<List<Route>>() {
            @Override
            public void onResponse(Call<List<Route>> call, Response<List<Route>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    routeAdapter.setRouteList(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<Route>> call, Throwable t) {
                Toast.makeText(RouteListActivity.this, "Greška u pretrazi", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onItemClick(Route route) {
        Intent intent = new Intent(RouteListActivity.this, RouteDetailsActivity.class);
        intent.putExtra("route_id", route.getId());
        intent.putExtra("mesto_polaska", route.getMestoPolaska());
        intent.putExtra("mesto_dolaska", route.getMestoDolaska());
        intent.putExtra("vreme_polaska", route.getVremePolaska());
        intent.putExtra("vreme_dolaska", route.getVremeDolaska());
        intent.putExtra("cena", route.getCena());
        intent.putExtra("slobodna_mesta", route.getSlobodnaMesta());
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        MenuItem myTicketsItem = menu.findItem(R.id.action_my_tickets);
        MenuItem logoutItem = menu.findItem(R.id.action_logout);

        if (userId == -1) {
            if (myTicketsItem != null) {
                myTicketsItem.setVisible(false);
            }
            if (logoutItem != null) {
                logoutItem.setTitle("Prijavi se");
            }
        } else {
            if ("admin".equals(userRole)) {
                if (myTicketsItem != null) {
                    myTicketsItem.setVisible(false);
                }
            } else {
                if (myTicketsItem != null) {
                    myTicketsItem.setVisible(true);
                }
            }
            if (logoutItem != null) {
                logoutItem.setTitle("Izloguj se");
            }
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_my_tickets) {
            Intent intent = new Intent(RouteListActivity.this, MyTicketsActivity.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
            return true;
        }

        if (id == R.id.action_logout) {
            if (userId == -1) {
                Intent intent = new Intent(RouteListActivity.this, LoginActivity.class);
                startActivity(intent);
            } else {
                SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.clear();
                editor.apply();
                Toast.makeText(this, "Uspešno ste se odjavili", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(RouteListActivity.this, RouteListActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}