package com.example.demo.service;

import com.example.demo.dto.IncidentExtraction;
import com.example.demo.entity.IncidentReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Service
public class IncidentService {
    
    private static final Logger log = LoggerFactory.getLogger(IncidentService.class);

    // AI thường sinh ngày tháng không đồng nhất. Ta định nghĩa một số format phổ biến
    private static final DateTimeFormatter[] FORMATTERS = {
            DateTimeFormatter.ISO_LOCAL_DATE_TIME, // yyyy-MM-dd'T'HH:mm:ss
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
    };

    /**
     * Hàm map dữ liệu thô (DTO) sang Entity chuẩn (Lập trình phòng thủ)
     */
    public IncidentReport convertExtractionToEntity(IncidentExtraction extraction) {
        log.info("Bắt đầu xử lý dữ liệu bóc tách từ LLM: {}", extraction);

        // 1. Xử lý và convert ngày tháng an toàn
        LocalDateTime safeReportTime = parseDateTimeSafely(extraction.reportTime());

        // 2. Làm sạch các trường String (ví dụ tránh null dẫn đến exception khi dùng phương thức chuỗi)
        String safeDriverId = (extraction.driverId() != null) ? extraction.driverId().trim() : "UNKNOWN_DRIVER";
        String safeIncidentType = (extraction.incidentType() != null) ? extraction.incidentType().trim() : "UNCLASSIFIED";

        // 3. Khởi tạo Entity (Đã được phòng thủ trong constructor)
        IncidentReport report = new IncidentReport(
                safeDriverId,
                safeIncidentType,
                extraction.description(),
                extraction.location(),
                safeReportTime,
                extraction.severity()
        );

        log.info("Chuyển đổi thành công sang JPA Entity bảo mật.");
        return report;
    }

    private LocalDateTime parseDateTimeSafely(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            log.warn("Report time bị thiếu từ LLM. Sử dụng thời gian hiện tại làm mặc định.");
            return LocalDateTime.now();
        }

        for (DateTimeFormatter formatter : FORMATTERS) {
            try {
                return LocalDateTime.parse(dateStr.trim(), formatter);
            } catch (DateTimeParseException ignored) {
                // Thử format tiếp theo
            }
        }

        log.warn("Không thể parse ngày tháng '{}' từ LLM. Sử dụng thời gian hiện tại làm dự phòng.", dateStr);
        return LocalDateTime.now(); // Fallback an toàn thay vì bắn vỡ ứng dụng
    }
}
