package com.elderlyhealth.olderhealthysystem.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// 🎯 修复：添加public修饰符
@Entity
@Table(name = "medication_records")
public class MedicationRecord {  // ✅ 添加public
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medication_id", nullable = false)
    private Medication medication;

    @NotNull
    @Column(name = "taken_date", nullable = false)
    private LocalDate takenDate;

    @Column(name = "taken_time")
    private LocalTime takenTime;

    @Column(name = "is_taken")
    private Boolean isTaken = false; // 是否已服用

    @Column(name = "actual_dosage")
    private String actualDosage; // 实际服用剂量

    @Column(length = 200)
    private String notes; // 备注

    @Column(name = "recorded_at")
    private LocalDateTime recordedAt;

    // 🎯 添加构造器和getter/setter
    public MedicationRecord() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Medication getMedication() {
        return medication;
    }

    public void setMedication(Medication medication) {
        this.medication = medication;
    }

    public LocalDate getTakenDate() {
        return takenDate;
    }

    public void setTakenDate(LocalDate takenDate) {
        this.takenDate = takenDate;
    }

    public LocalTime getTakenTime() {
        return takenTime;
    }

    public void setTakenTime(LocalTime takenTime) {
        this.takenTime = takenTime;
    }

    public Boolean getTaken() {
        return isTaken;
    }

    public void setTaken(Boolean taken) {
        isTaken = taken;
    }

    public String getActualDosage() {
        return actualDosage;
    }

    public void setActualDosage(String actualDosage) {
        this.actualDosage = actualDosage;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}
