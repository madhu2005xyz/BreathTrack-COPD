package com.simats.breathtrack;

public class NotificationPatient {

    private String appointmentId; // NEW FIELD
    private String name;
    private int age;
    private String gender;
    private String contact;
    private String email;
    private String address;
    private String durationSymptoms;
    private String copdConfirmed;
    private String symptoms;
    private String medications;
    private String allergies;
    private String smokingStatus;
    private String preferredDate;
    private String preferredTime;
    private String consultationMode;
    private String status; // pending / accepted / rejected

    public NotificationPatient(String appointmentId, String name, int age, String gender, String contact,
                               String email, String address, String durationSymptoms, String copdConfirmed,
                               String symptoms, String medications, String allergies, String smokingStatus,
                               String preferredDate, String preferredTime, String consultationMode, String status) {
        this.appointmentId = appointmentId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.contact = contact;
        this.email = email;
        this.address = address;
        this.durationSymptoms = durationSymptoms;
        this.copdConfirmed = copdConfirmed;
        this.symptoms = symptoms;
        this.medications = medications;
        this.allergies = allergies;
        this.smokingStatus = smokingStatus;
        this.preferredDate = preferredDate;
        this.preferredTime = preferredTime;
        this.consultationMode = consultationMode;
        this.status = status;
    }

    // Getters
    public String getAppointmentId() { return appointmentId; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public String getContact() { return contact; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public String getDurationSymptoms() { return durationSymptoms; }
    public String getCopdConfirmed() { return copdConfirmed; }
    public String getSymptoms() { return symptoms; }
    public String getMedications() { return medications; }
    public String getAllergies() { return allergies; }
    public String getSmokingStatus() { return smokingStatus; }
    public String getPreferredDate() { return preferredDate; }
    public String getPreferredTime() { return preferredTime; }
    public String getConsultationMode() { return consultationMode; }
    public String getStatus() { return status; }

    // Setters
    public void setStatus(String status) { this.status = status; }
}
