package com.model;

import jakarta.persistence.*;

@Entity
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long prescriptionId;

    // Example fields
    private String medicineName;
    private String dosage;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public Prescription() {
	}

	public Prescription(Long prescriptionId, String medicineName, String dosage, User user) {
		super();
		this.prescriptionId = prescriptionId;
		this.medicineName = medicineName;
		this.dosage = dosage;
		this.user = user;
	}

    public Long getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(Long prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

	
}
