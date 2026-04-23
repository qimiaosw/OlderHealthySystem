package com.elderlyhealth.olderhealthysystem.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "medications")
public class Medication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "用户不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "药品名称不能为空")
    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 200)
    private String description; // 药品描述

    @NotBlank(message = "剂量不能为空")
    @Column(nullable = false, length = 50)
    private String dosage; // 剂量

    @NotBlank(message = "用药频率不能为空")
    @Column(nullable = false, length = 100)
    private String frequency; // 频率：每天几次

    @NotNull(message = "开始日期不能为空")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    // 提醒时间
    @Column(name = "reminder_times")
    @ElementCollection
    @CollectionTable(name = "medication_reminder_times", joinColumns = @JoinColumn(name = "medication_id"))
    private List<LocalTime> reminderTimes = new ArrayList<>();

    @Column(name = "is_active")
    private Boolean isActive = true; // 是否生效

    // 药品库存
    @Column(name = "stock_quantity")
    private Integer stockQuantity; // 剩余数量

    @Column(name = "total_quantity")
    private Integer totalQuantity; // 总数量

    @Column(name = "unit")
    private String unit; // 单位：片、粒等

    // 用药说明
    @Column(name = "instructions", length = 500)
    private String instructions; // 用药说明

    @Column(name = "created_at", updatable = false)
    private LocalDate createdAt;

    public Medication() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDate.now();
        }
    }

    public Medication(Long id, User user, String name, String description, String dosage, String frequency, LocalDate startDate, LocalDate endDate, List<LocalTime> reminderTimes, Boolean isActive, Integer stockQuantity, Integer totalQuantity, String unit, String instructions, LocalDate createdAt) {
        this.id = id;
        this.user = user;
        this.name = name;
        this.description = description;
        this.dosage = dosage;
        this.frequency = frequency;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reminderTimes = reminderTimes;
        this.isActive = isActive;
        this.stockQuantity = stockQuantity;
        this.totalQuantity = totalQuantity;
        this.unit = unit;
        this.instructions = instructions;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public List<LocalTime> getReminderTimes() {
        return reminderTimes;
    }

    public void setReminderTimes(List<LocalTime> reminderTimes) {
        this.reminderTimes = reminderTimes;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public Integer getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Integer totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }
}

