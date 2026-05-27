package com.shivam.medpulsespringboot.Adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shivam.medpulsespringboot.Models.Medicine;
import com.shivam.medpulsespringboot.R;
import com.shivam.medpulsespringboot.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.MedicineViewHolder> {

    private List<Medicine> medicineList;
    private Context context;

    public MedicineAdapter(List<Medicine> medicineList, Context context) {
        this.medicineList = medicineList;
        this.context = context;
    }

    public void updateData(List<Medicine> newList) {
        this.medicineList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MedicineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_medicine_monitoring, parent, false);
        return new MedicineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicineViewHolder holder, int position) {
        Medicine medicine = medicineList.get(position);

        holder.tvMedName.setText(medicine.getName());
        holder.tvTime.setText(medicine.getReminderTime());

        String foodText = Boolean.TRUE.equals(medicine.getIsBeforeFood())
                ? "Before Food"
                : "After Food";

        holder.tvTiming.setText(medicine.getAmount() + " " + medicine.getUnit() + " • " + foodText);

        setStatusBadge(holder, medicine.getStatus());

        holder.itemView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Medicine")
                    .setMessage("Delete " + medicine.getName() + "?")
                    .setPositiveButton("Yes", (d, w) -> deleteMedicineFromServer(medicine))
                    .setNegativeButton("No", null)
                    .show();
            return true;
        });
    }

    private void setStatusBadge(MedicineViewHolder holder, String status) {
        if (status == null || status.equalsIgnoreCase("PENDING")) {
            holder.tvStatus.setText("! Pending");
            holder.tvStatus.setTextColor(Color.parseColor("#EF6C00"));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_orange);

        } else if (status.equalsIgnoreCase("TAKEN")) {
            holder.tvStatus.setText("Taken");
            holder.tvStatus.setTextColor(Color.parseColor("#2E7D32"));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_green);

        } else if (status.equalsIgnoreCase("MISSED") || status.equalsIgnoreCase("SKIPPED")) {
            holder.tvStatus.setText("Skipped");
            holder.tvStatus.setTextColor(Color.parseColor("#EF4444"));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_red);

        } else {
            holder.tvStatus.setText(status);
            holder.tvStatus.setTextColor(Color.parseColor("#4B5563"));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_orange);
        }
    }

    private void deleteMedicineFromServer(Medicine medicine) {
        if (medicine.getPatientId() == null || medicine.getMedicineId() == null) {
            Toast.makeText(context, "Delete failed: missing medicine id", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d("DELETE_DEBUG", "patientId=" + medicine.getPatientId()
                + ", medicineId=" + medicine.getMedicineId());

        RetrofitClient.getMedicineService()
                .deleteMedicine(medicine.getPatientId(), medicine.getMedicineId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        Log.d("DELETE_DEBUG", "Response code=" + response.code());

                        if (response.isSuccessful()) {
                            int currentPosition = holderSafePosition(medicine);

                            if (currentPosition != -1) {
                                medicineList.remove(currentPosition);
                                notifyItemRemoved(currentPosition);
                                notifyItemRangeChanged(currentPosition, medicineList.size());
                            }

                            Toast.makeText(context, "Deleted!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Delete failed: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Log.e("DELETE_DEBUG", "Error: " + t.getMessage());
                        Toast.makeText(context, "Delete error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private int holderSafePosition(Medicine medicine) {
        for (int i = 0; i < medicineList.size(); i++) {
            Medicine item = medicineList.get(i);
            if (medicine.getMedicineId() != null && medicine.getMedicineId().equals(item.getMedicineId())) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int getItemCount() {
        return medicineList != null ? medicineList.size() : 0;
    }

    public static class MedicineViewHolder extends RecyclerView.ViewHolder {
        TextView tvMedName, tvTime, tvTiming, tvStatus;

        public MedicineViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMedName = itemView.findViewById(R.id.tvMedName);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvTiming = itemView.findViewById(R.id.tvTiming);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}