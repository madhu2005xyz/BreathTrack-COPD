package com.simats.breathtrack;

import java.io.Serializable;
import java.util.ArrayList;

public class Patient implements Serializable {
    private String id;
    private String name;
    private int age;
    private String phone;
    private String status;
    private String diagnosis;

    // new fields
    private String gender;
    private String height; // keep as string to allow "170 cm"
    private String weight; // "70 kg"
    private String occupation;

    // vaccination dates
    private String pneumococcalDate;
    private String fluDate;
    private String pertussisDate;
    private String shinglesDate1;
    private String shinglesDate2;

    // questionnaire answers (0-5 each) — length should be 8
    private ArrayList<Integer> answers;

    // vitals / lung function placeholders
    private String temperature;
    private String spo2;
    private String lungFunction;

    public Patient() {
        // default
    }

    // Existing lighter constructors kept for compatibility
    public Patient(String name, int age, String phone, String status) {
        this.name = name;
        this.age = age;
        this.phone = phone;
        this.status = status;
        this.answers = new ArrayList<>();
    }

    public Patient(String id, String name, String diagnosis, String age, String status, String phone) {
        this.id = id;
        this.name = name;
        this.diagnosis = diagnosis;
        this.age = Integer.parseInt(age);
        this.status = status;
        this.phone = phone;
        this.answers = new ArrayList<>();
    }

    // Full constructor (optional)
    public Patient(String id, String name, int age, String phone, String status, String diagnosis,
                   String gender, String height, String weight, String occupation) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.phone = phone;
        this.status = status;
        this.diagnosis = diagnosis;
        this.gender = gender;
        this.height = height;
        this.weight = weight;
        this.occupation = occupation;
        this.answers = new ArrayList<>();
    }

    // Getters & setters
    public String getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getPhone() { return phone; }
    public String getStatus() { return status; }
    public String getDiagnosis() { return diagnosis; }

    public String getGender() { return gender; }
    public String getHeight() { return height; }
    public String getWeight() { return weight; }
    public String getOccupation() { return occupation; }

    public String getPneumococcalDate() { return pneumococcalDate; }
    public String getFluDate() { return fluDate; }
    public String getPertussisDate() { return pertussisDate; }
    public String getShinglesDate1() { return shinglesDate1; }
    public String getShinglesDate2() { return shinglesDate2; }

    public ArrayList<Integer> getAnswers() { return answers; }

    public String getTemperature() { return temperature; }
    public String getSpo2() { return spo2; }
    public String getLungFunction() { return lungFunction; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setStatus(String status) { this.status = status; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public void setGender(String gender) { this.gender = gender; }
    public void setHeight(String height) { this.height = height; }
    public void setWeight(String weight) { this.weight = weight; }
    public void setOccupation(String occupation) { this.occupation = occupation; }

    public void setPneumococcalDate(String pneumococcalDate) { this.pneumococcalDate = pneumococcalDate; }
    public void setFluDate(String fluDate) { this.fluDate = fluDate; }
    public void setPertussisDate(String pertussisDate) { this.pertussisDate = pertussisDate; }
    public void setShinglesDate1(String shinglesDate1) { this.shinglesDate1 = shinglesDate1; }
    public void setShinglesDate2(String shinglesDate2) { this.shinglesDate2 = shinglesDate2; }

    public void setAnswers(ArrayList<Integer> answers) { this.answers = answers; }

    public void setTemperature(String temperature) { this.temperature = temperature; }
    public void setSpo2(String spo2) { this.spo2 = spo2; }
    public void setLungFunction(String lungFunction) { this.lungFunction = lungFunction; }

    // convenience: compute aggregated value (rounded average of answers)
    public int computeAggregateScore() {
        if (answers == null || answers.size() == 0) return 0;
        int sum = 0;
        for (Integer v : answers) {
            if (v != null) sum += v;
        }
        double avg = (double) sum / answers.size();
        return (int) Math.round(avg); // rounded average as requested single number
    }
}
