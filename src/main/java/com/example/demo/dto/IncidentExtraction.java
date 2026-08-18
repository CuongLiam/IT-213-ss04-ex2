package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * DTO đại diện cho dữ liệu thô bóc tách từ AI thông qua BeanOutputConverter.
 * - Sử dụng Record để đảm bảo tính bất biến (Immutability).
 * - Dữ liệu thô từ AI thường không ổn định, nên dùng String hoặc các kiểu dữ liệu lỏng lẻo
 *   để tránh lỗi parse JSON, sau đó mới dùng logic nghiệp vụ để parse và validate sau.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record IncidentExtraction(
    @JsonProperty("driver_id")
    String driverId,
    
    @JsonProperty("incident_type")
    String incidentType,
    
    @JsonProperty("description")
    String description,
    
    @JsonProperty("location")
    String location,
    
    @JsonProperty("report_time")
    String reportTime, // Dùng String để hứng dữ liệu từ AI thay vì LocalDateTime để tránh lỗi format
    
    @JsonProperty("severity")
    String severity
) {}
