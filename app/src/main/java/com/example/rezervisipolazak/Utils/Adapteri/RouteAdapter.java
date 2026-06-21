package com.example.rezervisipolazak.Utils.Adapteri;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.rezervisipolazak.Utils.Modeli.Route;
import com.example.rezervisipolazak.R;

import java.util.List;

public class RouteAdapter extends RecyclerView.Adapter<RouteAdapter.RouteViewHolder> {

    private List<Route> routeList;
    private OnItemClickListener listener;


    public interface OnItemClickListener {
        void onItemClick(Route route);
    }


    public RouteAdapter(List<Route> routeList, OnItemClickListener listener) {
        this.routeList = routeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RouteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_route, parent, false);
        return new RouteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RouteViewHolder holder, int position) {
        Route currentRoute = routeList.get(position);

        holder.tvRelacija.setText(currentRoute.getMestoPolaska() + " ➔ " + currentRoute.getMestoDolaska());
        holder.tvPolazak.setText("Polazak: " + currentRoute.getVremePolaska());
        holder.tvDolazak.setText("Dolazak: " + currentRoute.getVremeDolaska());
        holder.tvCena.setText(String.format("%.2f RSD", currentRoute.getCena()));
        holder.tvMesta.setText("Slobodno: " + currentRoute.getSlobodnaMesta() + " mesta");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(currentRoute);
            }
        });
    }

    @Override
    public int getItemCount() {
        return routeList != null ? routeList.size() : 0;
    }

    public void setRouteList(List<Route> newList) {
        this.routeList = newList;
        notifyDataSetChanged();
    }

    static class RouteViewHolder extends RecyclerView.ViewHolder {
        TextView tvRelacija, tvPolazak, tvDolazak, tvCena, tvMesta;

        public RouteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRelacija = itemView.findViewById(R.id.tvRelacija);
            tvPolazak = itemView.findViewById(R.id.tvPolazak);
            tvDolazak = itemView.findViewById(R.id.tvDolazak);
            tvCena = itemView.findViewById(R.id.tvCena);
            tvMesta = itemView.findViewById(R.id.tvMesta);
        }
    }
}