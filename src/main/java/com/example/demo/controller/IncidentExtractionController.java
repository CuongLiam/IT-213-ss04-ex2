package com.example.demo.controller;

import com.example.demo.dto.IncidentExtraction;
import com.example.demo.entity.IncidentReport;
import com.example.demo.model.MessageRequest;
import com.example.demo.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/incident")
public class IncidentExtractionController {

    private final ChatModel chatModel;
    private final IncidentService incidentService;

    public IncidentExtractionController(ChatModel chatModel, IncidentService incidentService) {
        this.chatModel = chatModel;
        this.incidentService = incidentService;
    }

    @PostMapping("/extract")
    public IncidentReport extractIncident(@Valid @RequestBody MessageRequest request) {
        // 1. Khởi tạo BeanOutputConverter để yêu cầu LLM trả về đúng cấu trúc Record DTO
        var converter = new BeanOutputConverter<>(IncidentExtraction.class);
        
        // 2. Tạo System Prompt ép LLM phải trả về JSON đúng format
        String systemInstruction = "Bạn là trợ lý AI phân tích dữ liệu hệ thống CRM. " +
                "Nhiệm vụ của bạn là bóc tách đoạn tin nhắn báo cáo sự cố thành JSON chính xác theo cấu trúc sau. " +
                "Chỉ trả về JSON, không giải thích thêm.\n" +
                converter.getFormat();

        // 3. Gửi Prompt đến LLM
        Prompt prompt = new Prompt(List.of(
                new SystemMessage(systemInstruction),
                new UserMessage(request.getPrompt())
        ));
        
        ChatResponse chatResponse = chatModel.call(prompt);
        String rawJson = chatResponse.getResult().getOutput().getContent();

        // 4. Parse JSON trả về thành Record DTO (An toàn, dữ liệu thô)
        IncidentExtraction extraction = converter.convert(rawJson);

        // 5. Gọi Service chuyển đổi DTO sang JPA Entity (có xử lý Lập trình phòng thủ)
        return incidentService.convertExtractionToEntity(extraction);
    }
}
