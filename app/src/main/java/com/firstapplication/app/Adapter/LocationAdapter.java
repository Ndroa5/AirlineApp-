package com.firstapplication.app.Adapter;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.firstapplication.app.Model.Location;
import com.firstapplication.app.R;

import java.util.List;

public class LocationAdapter extends RecyclerView.Adapter<LocationAdapter.ViewHolder> {

  private List<Location> locationList;
  private OnLocationClickListener listener;

  public interface OnLocationClickListener {
    void onEditClick(Location location);
    void onDeleteClick(Location location);
  }

  public LocationAdapter(List<Location> locationList, OnLocationClickListener listener) {
    this.locationList = locationList;
    this.listener = listener;
  }

  @NonNull
  @Override
  public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.location_item, parent, false);
    return new ViewHolder(view);
  }

  @Override
  public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
    Location location = locationList.get(position);
    holder.locationName.setText(location.getName());

    holder.editButton.setOnClickListener(v -> listener.onEditClick(location));
    holder.deleteButton.setOnClickListener(v -> listener.onDeleteClick(location));
  }

  @Override
  public int getItemCount() {
    return locationList.size();
  }

  public void updateList(List<Location> newLocationList) {
    locationList = newLocationList;
    notifyDataSetChanged(); // Osvetli promene u listi
  }

  public class ViewHolder extends RecyclerView.ViewHolder {
    public TextView locationName;
    public Button editButton, deleteButton;

    public ViewHolder(@NonNull View itemView) {
      super(itemView);
      locationName = itemView.findViewById(R.id.location_name);
      editButton = itemView.findViewById(R.id.edit_button);
      deleteButton = itemView.findViewById(R.id.delete_button);
    }
  }
}


