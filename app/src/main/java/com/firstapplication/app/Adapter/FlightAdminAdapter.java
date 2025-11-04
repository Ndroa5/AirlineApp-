package com.firstapplication.app.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.firstapplication.app.Model.Flight;
import com.firstapplication.app.R;

import java.util.List;

public class FlightAdminAdapter extends RecyclerView.Adapter<FlightAdminAdapter.ViewHolder> {

    public interface OnFlightClickListener {
        void onEditClick(Flight flight);
        void onDeleteClick(Flight flight);
    }

    private List<Flight> flightList;
    private OnFlightClickListener listener;

    public FlightAdminAdapter(List<Flight> flightList, OnFlightClickListener listener) {
        this.flightList = flightList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.flight_item_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Flight flight = flightList.get(position);

        holder.route.setText(flight.getFrom() + " → " + flight.getTo());
        holder.date.setText(flight.getDate());
        holder.price.setText("$" + flight.getPrice());

        holder.edit.setOnClickListener(v -> listener.onEditClick(flight));
        holder.delete.setOnClickListener(v -> listener.onDeleteClick(flight));
    }

    @Override
    public int getItemCount() {
        return flightList.size();
    }

    public void updateList(List<Flight> newList) {
        this.flightList = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView route, date, price;
        Button edit, delete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            route = itemView.findViewById(R.id.flightRoute);
            date = itemView.findViewById(R.id.flightDate);
            price = itemView.findViewById(R.id.flightPrice);
            edit = itemView.findViewById(R.id.editBtn);
            delete = itemView.findViewById(R.id.deleteBtn);
        }
    }
}
