package com.elderlyhealth.olderhealthysystem.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "health_records")
public class HealthRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "record_date", nullable = false)
    private LocalDate recordDate;

    @Column(name = "record_time")
    private LocalTime recordTime;

    // 血压相关
    @Column(name = "systolic_pressure")
    private Integer systolicPressure; // 收缩压

    @Column(name = "diastolic_pressure")
    private Integer diastolicPressure; // 舒张压

    // 心率
    @Column(name = "heart_rate")
    private Integer heartRate;

    // 血糖
    @Column(name = "blood_sugar")
    private BigDecimal bloodSugar; // mmol/L

    // 血氧饱和度
    @Column(name = "blood_oxygen")
    private Integer bloodOxygen; // %

    // 体重
    @Column(name = "weight")
    private BigDecimal weight; // kg

    // 体温
    @Column(name = "temperature")
    private BigDecimal temperature; // ℃

    // 步数
    @Column(name = "steps")
    private Integer steps;

    // 睡眠时长
    @Column(name = "sleep_hours")
    private BigDecimal sleepHours;

    // 数据来源
    @Enumerated(EnumType.STRING)
    @Column(name = "data_source")
    private DataSource dataSource = DataSource.MANUAL;

    @Column(length = 500)
    private String notes; // 备注

    // 数据质量标记
    @Column(name = "is_abnormal")
    private Boolean isAbnormal = false;

    @Column(name = "abnormal_reason")
    private String abnormalReason;

    @Column(name = "recorded_at")
    private LocalDateTime recordedAt;

    // 构造器
    public HealthRecord() {}

    public HealthRecord(User user, LocalDate recordDate, LocalTime recordTime) {
        this.user = user;
        this.recordDate = recordDate;
        this.recordTime = recordTime;
    }

    // Getter和Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }

    public LocalTime getRecordTime() { return recordTime; }
    public void setRecordTime(LocalTime recordTime) { this.recordTime = recordTime; }

    public Integer getSystolicPressure() { return systolicPressure; }
    public void setSystolicPressure(Integer systolicPressure) { this.systolicPressure = systolicPressure; }

    public Integer getDiastolicPressure() { return diastolicPressure; }
    public void setDiastolicPressure(Integer diastolicPressure) { this.diastolicPressure = diastolicPressure; }

    public Integer getHeartRate() { return heartRate; }
    public void setHeartRate(Integer heartRate) { this.heartRate = heartRate; }

    public BigDecimal getBloodSugar() { return bloodSugar; }
    public void setBloodSugar(BigDecimal bloodSugar) { this.bloodSugar = bloodSugar; }

    public Integer getBloodOxygen() { return bloodOxygen; }
    public void setBloodOxygen(Integer bloodOxygen) { this.bloodOxygen = bloodOxygen; }

    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }

    public BigDecimal getTemperature() { return temperature; }
    public void setTemperature(BigDecimal temperature) { this.temperature = temperature; }

    public Integer getSteps() { return steps; }
    public void setSteps(Integer steps) { this.steps = steps; }

    public BigDecimal getSleepHours() { return sleepHours; }
    public void setSleepHours(BigDecimal sleepHours) { this.sleepHours = sleepHours; }

    public DataSource getDataSource() { return dataSource; }
    public void setDataSource(DataSource dataSource) { this.dataSource = dataSource; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Boolean getIsAbnormal() { return isAbnormal; }
    public void setIsAbnormal(Boolean isAbnormal) { this.isAbnormal = isAbnormal; }

    public String getAbnormalReason() { return abnormalReason; }
    public void setAbnormalReason(String abnormalReason) { this.abnormalReason = abnormalReason; }

    public LocalDateTime getRecordedAt() { return recordedAt; }
    public void setRecordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }

    @PrePersist
    protected void onCreate() {
        if (recordedAt == null) {
            recordedAt = LocalDateTime.now();
        }
    }
}

// 数据来源枚举
enum DataSource {
    MANUAL,     // 手动录入
    DEVICE      // 设备同步
}