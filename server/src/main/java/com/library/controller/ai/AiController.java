package com.library.controller.ai;

import com.library.dto.response.Result;
import com.library.service.AiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    @PostMapping("/chat")
    public Result<Map<String, Object>> chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        Map<String, Object> result = aiService.chat(message);
        return Result.success(result);
    }

    @PostMapping("/summary/{bookId}")
    public Result<Map<String, Object>> summary(@PathVariable Long bookId) {
        Map<String, Object> result = aiService.summarize(bookId);
        return Result.success(result);
    }

    @PostMapping("/sentiment")
    public Result<Map<String, Object>> sentiment(@RequestBody Map<String, String> request) {
        String text = request.get("text");
        Map<String, Object> result = aiService.analyzeSentiment(text);
        return Result.success(result);
    }
}
