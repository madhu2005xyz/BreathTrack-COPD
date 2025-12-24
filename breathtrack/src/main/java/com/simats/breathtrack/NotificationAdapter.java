package com.simats.breathtrack;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.simats.breathtrack.R;


import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.PatientViewHolder> {

    private List<NotificationPatient> patientList;
    private final Context context;
    private final List<NotificationPatient> originalList;

    private static final String UPDATE_URL = "http://14.139.187.229:8081/breathtrack/update_appointment_status.php";

    public NotificationAdapter(Context context, List<NotificationPatient> patientList) {
        this.context = context;
        this.patientList = new ArrayList<>(patientList);
        this.originalList = new ArrayList<>(patientList);
    }

    @NonNull
    @Override
    public PatientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_notification_patient, parent, false);
        return new PatientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PatientViewHolder holder, int position) {
        NotificationPatient patient = patientList.get(position);

        holder.tvName.setText(patient.getName());
        holder.tvAgeDiagnosisPhone.setText(
                "Age: " + patient.getAge() +
                        " | Gender: " + patient.getGender() +
                        " | Symptoms: " + patient.getSymptoms() +
                        " | Phone: " + patient.getContact()
        );

        // Set background color based on status
        switch (patient.getStatus()) {
            case "accepted":
                holder.itemView.setBackgroundColor(0xFFD0F0C0); // light green
                break;
            case "rejected":
                holder.itemView.setBackgroundColor(0xFFF4C2C2); // light red
                break;
            default:
                holder.itemView.setBackgroundColor(0xFFFFFFE0); // light yellow
                break;
        }

        // ✅ Accept button
        holder.btnAccept.setOnClickListener(v -> {
            patient.setStatus("accepted");
            notifyItemChanged(position);
            updateStatusOnServer(patient.getAppointmentId(), "accepted");
        });

        // ❌ Reject button
        holder.btnReject.setOnClickListener(v -> {
            patient.setStatus("rejected");
            notifyItemChanged(position);
            updateStatusOnServer(patient.getAppointmentId(), "rejected");
        });

        // 👁️ View patient details
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, PatientFormActivity.class);
            intent.putExtra("name", patient.getName());
            intent.putExtra("age", String.valueOf(patient.getAge()));
            intent.putExtra("gender", patient.getGender());
            intent.putExtra("contact", patient.getContact());
            intent.putExtra("email", patient.getEmail());
            intent.putExtra("address", patient.getAddress());
            intent.putExtra("durationSymptoms", patient.getDurationSymptoms());
            intent.putExtra("copdConfirmed", patient.getCopdConfirmed());
            intent.putExtra("symptoms", patient.getSymptoms());
            intent.putExtra("medications", patient.getMedications());
            intent.putExtra("allergies", patient.getAllergies());
            intent.putExtra("smokingStatus", patient.getSmokingStatus());
            intent.putExtra("preferredDate", patient.getPreferredDate());
            intent.putExtra("preferredTime", patient.getPreferredTime());
            intent.putExtra("consultationMode", patient.getConsultationMode());
            intent.putExtra("status", patient.getStatus());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return patientList.size();
    }

    static class PatientViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAgeDiagnosisPhone;
        ImageView ivPatientIcon;
        Button btnAccept, btnReject;

        public PatientViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPatientIcon = itemView.findViewById(R.id.ivPatientIcon);
            tvName = itemView.findViewById(R.id.tvName);
            tvAgeDiagnosisPhone = itemView.findViewById(R.id.tvAgeDiagnosisPhone);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }

    // 🔍 Search filter
    public void filter(String text) {
        patientList.clear();
        if (text.isEmpty()) {
            patientList.addAll(originalList);
        } else {
            for (NotificationPatient p : originalList) {
                if (p.getName().toLowerCase().contains(text.toLowerCase())) {
                    patientList.add(p);
                }
            }
        }
        notifyDataSetChanged();
    }

    // 🌐 Update status on the server
    private void updateStatusOnServer(String appointmentId, String status) {
        new AsyncTask<Void, Void, String>() {
            @Override
            protected String doInBackground(Void... voids) {
                try {
                    URL url = new URL(UPDATE_URL);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Content-Type", "application/json");
                    conn.setDoOutput(true);

                    JSONObject data = new JSONObject();
                    data.put("appointment_id", appointmentId);
                    data.put("status", status);

                    OutputStream os = conn.getOutputStream();
                    os.write(data.toString().getBytes());
                    os.flush();
                    os.close();

                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) sb.append(line);
                    reader.close();
                    conn.disconnect();
                    return sb.toString();
                } catch (Exception e) {
                    return "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}";
                }
            }

            @Override
            protected void onPostExecute(String result) {
                try {
                    JSONObject obj = new JSONObject(result);
                    if (obj.getString("status").equals("success")) {
                        Toast.makeText(context, "Status updated to " + status, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Failed to update status", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(context, "Error updating status", Toast.LENGTH_SHORT).show();
                }
            }
        }.execute();
    }
}
