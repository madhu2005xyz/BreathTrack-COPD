package com.simats.breathtrack;

import android.content.Context;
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


public class PatientListAdapter extends RecyclerView.Adapter<PatientListAdapter.VH> {

    private final Context ctx;
    private final List<Patient> original;
    private final List<Patient> filtered;

    public PatientListAdapter(Context ctx, List<Patient> patients) {
        this.ctx = ctx;
        this.original = new ArrayList<>(patients);
        this.filtered = new ArrayList<>(patients);
    }

    // ✅ Update patient list dynamically
    public void setPatients(List<Patient> newPatients) {
        original.clear();
        original.addAll(newPatients);
        filtered.clear();
        filtered.addAll(newPatients);
        notifyDataSetChanged();
    }

    // ✅ Search filter
    public void filter(String q) {
        String query = q == null ? "" : q.toLowerCase().trim();
        filtered.clear();
        if (query.isEmpty()) {
            filtered.addAll(original);
        } else {
            for (Patient p : original) {
                String combined = (p.getId() + " " + p.getName() + " " + p.getDiagnosis() + " " + p.getAge()).toLowerCase();
                if (combined.contains(query)) filtered.add(p);
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_patient_list, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Patient p = filtered.get(position);
        holder.tvName.setText("Patient name: " + p.getName());
        holder.tvDiagnosis.setText("Diagnosis: " + p.getDiagnosis());
        holder.tvAge.setText("Age: " + p.getAge());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(ctx, SubmitPatientReportActivity.class);
            intent.putExtra("patient_id", p.getId());
            intent.putExtra("patient_name", p.getName());
            ctx.startActivity(intent);
        });
    }


    @Override
    public int getItemCount() {
        return filtered.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvDiagnosis, tvAge;

        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvDiagnosis = itemView.findViewById(R.id.tvDiagnosis);
            tvAge = itemView.findViewById(R.id.tvAge);
        }
    }
}
