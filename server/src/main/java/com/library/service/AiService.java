package com.library.service;

import java.util.Map;

public interface AiService {
    Map<String, Object> chat(String message);
    Map<String, Object> summarize(Long bookId);
    Map<String, Object> analyzeSentiment(String text);
}
