package com.healthcare.skindetector.models;
public class Patient {
    private int patientId;
    private String name;
    private int age;
    private String phone;
    private String email;
    private Diagnosis latestDiagnosis;

    public Patient() {}

    public int getPatientId() {
        return patientId;
    }
    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
 

    public Diagnosis getLatestDiagnosis() {
        return latestDiagnosis;
    }

    public void setLatestDiagnosis(Diagnosis latestDiagnosis) {
        this.latestDiagnosis = latestDiagnosis;
    }

    




    public int getAge() {
        return age;
    }
    public void setAge(int age) {
        this.age = age;
    }
    public String getPhone() {
        return phone;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    @Override
    public String toString() {
        return name + " (Age: " + age + ")";
    }
}
