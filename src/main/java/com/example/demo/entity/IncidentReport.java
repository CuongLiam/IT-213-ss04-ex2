package com.example.demo.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * JPA Entity biểu diễn dữ liệu an toàn được lưu xuống Database.
 * - Tuân thủ Lập trình phòng thủ (Defensive Programming).
 * - Đóng gói hoàn toàn các Setter và Constructor mặc định.
 */
@Entity
@Table(name = "incident_reports")
public class IncidentReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "driver_id", nullable = false)
    private String driverId;

    @Column(name = "incident_type", nullable = false)
    private String incidentType;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "location")
    private String location;

    @Column(name = "report_time", nullable = false)
    private LocalDateTime reportTime;

    @Column(name = "severity")
    private String severity;

    /**
     * Default constructor bắt buộc của Hibernate.
     * Để access modifier là protected để ngăn cản việc tạo Entity rỗng từ code nghiệp vụ,
     * đảm bảo tính đóng gói và an toàn dữ liệu.
     */
    protected IncidentReport() {
    }

    /**
     * Constructor duy nhất dùng để map dữ liệu từ DTO sang Entity.
     * Chứa logic business validation để chặn đứng dữ liệu rác từ AI.
     */
    public IncidentReport(String driverId, String incidentType, String description, 
                          String location, LocalDateTime reportTime, String severity) {
        
        // Defensive validation (Kiểm tra dữ liệu khắt khe trước khi khởi tạo)
        if (driverId == null || driverId.trim().isEmpty()) {
            throw new IllegalArgumentException("Driver ID không được để trống");
        }
        if (incidentType == null || incidentType.trim().isEmpty()) {
            throw new IllegalArgumentException("Incident Type không được để trống");
        }
        if (reportTime == null) {
            throw new IllegalArgumentException("Report Time không được null");
        }

        this.driverId = driverId;
        this.incidentType = incidentType;
        this.description = description;
        this.location = location;
        this.reportTime = reportTime;
        this.severity = severity;
    }

    // Chỉ cung cấp Getters để giữ tính bất biến của Entity sau khi khởi tạo
    
    public Long getId() {
        return id;
    }

    public String getDriverId() {
        return driverId;
    }

    public String getIncidentType() {
        return incidentType;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public LocalDateTime getReportTime() {
        return reportTime;
    }

    public String getSeverity() {
        return severity;
    }
}
