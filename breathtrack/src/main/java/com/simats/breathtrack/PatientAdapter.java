package com.simats.breathtrack;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import com.simats.breathtrack.R;


public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.PatientViewHolder> {

    private List<Patient> patientList;
    private List<Patient> fullList; // backup for search/filter

    public PatientAdapter(List<Patient> patientList) {
        this.patientList = new ArrayList<>(patientList);
        this.fullList = new ArrayList<>(patientList);
    }

    @NonNull
    @Override
    public PatientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_patient, parent, false);
        return new PatientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PatientViewHolder holder, int position) {
        Patient patient = patientList.get(position);
        holder.tvName.setText(patient.getName());
        holder.tvAgePhone.setText("Age: " + patient.getAge() + " | Phone: " + patient.getPhone());

        // ✅ Navigate to PatientDetailActivity on click
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), PatientDetailActivity.class);

            // ✅ Fix: Pass only the patient_id (string)
            intent.putExtra("patient_id", patient.getId());

            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return patientList.size();
    }

    // 🔍 Filter for search bar
    public void filter(String text) {
        patientList.clear();
        if (text.isEmpty()) {
            patientList.addAll(fullList);
        } else {
            text = text.toLowerCase();
            for (Patient p : fullList) {
                if ((p.getName() != null && p.getName().toLowerCase().contains(text)) ||
                        String.valueOf(p.getAge()).contains(text) ||
                        (p.getPhone() != null && p.getPhone().contains(text)) ||
                        (p.getStatus() != null && p.getStatus().toLowerCase().contains(text))) {
                    patientList.add(p);
                }
            }
        }
        notifyDataSetChanged();
    }

    // 📋 Update list after filtering by status
    public void updateList(List<Patient> filteredList) {
        patientList.clear();
        patientList.addAll(filteredList);
        fullList.clear();
        fullList.addAll(filteredList);
        notifyDataSetChanged();
    }

    static class PatientViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAgePhone;

        public PatientViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvAgePhone = itemView.findViewById(R.id.tvAgePhone);
        }
    }
}
