package com.example.rezervisipolazak.Utils;

import com.example.rezervisipolazak.Utils.Modeli.Route;
import com.example.rezervisipolazak.Utils.Modeli.Ticket;
import com.example.rezervisipolazak.Utils.Modeli.User;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {


    @POST("api/login")
    Call<User> loginUser(@Body User user);

    @POST("api/register")
    Call<User> registerUser(@Body User user);

    @GET("api/routes")
    Call<List<Route>> getAllRoutes();

    @GET("api/routes/search")
    Call<List<Route>> searchRoutes(@Query("query") String query);

    @POST("api/routes")
    Call<Route> createRoute(@Body Route route);

    @POST("api/tickets")
    Call<Ticket> buyTicket(@Body Ticket newTicket);

    @GET("api/tickets/user/{userId}")
    Call<List<Ticket>> getUserTickets(@Path("userId") int userId);
}