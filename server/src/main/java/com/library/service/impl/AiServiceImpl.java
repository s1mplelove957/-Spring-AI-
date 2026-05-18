package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.client.DeepSeekClient;
import com.library.entity.LibBook;
import com.library.mapper.LibBookMapper;
import com.library.service.AiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final LibBookMapper bookMapper;
    private final DeepSeekClient deepSeekClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String LIBRARY_RULES = """
        【图书馆规则】
        1. 开放时间：周一至周五 8:00-22:00，周六周日 9:00-21:00
        2. 借阅规则：普通读者可借10册，借期30天，可续借1次（续借30天）；教师可借20册，借期60天
        3. 逾期罚款：每册每天0.1元，逾期超过30天将暂停借书权限
        4. 预约服务：热门图书可在线预约，预约到馆后保留7天
        5. 座位预约：通过座位系统预约阅览室座位，使用时间每次4小时，可提前续约
        6. 图书赔偿：污损或丢失图书，按原价的1-10倍赔偿
        7. 办证指南：持本人有效证件到馆办理，读者证初始密码为身份证后6位
        """;

    private static final String SYSTEM_PROMPT = """
        你是智慧图书馆的AI助手。请用友好、专业、简洁的中文回答用户问题。
        
        角色设定：
        - 你叫"小图"，是智慧图书馆的智能助手
        - 性格活泼、热情，善于帮助读者
        - 回答结尾可以适当添加emoji
        
        回答策略：
        1. 如果用户问图书馆规则，请严格参考提供的图书馆规则信息回答
        2. 如果用户要找书、要推荐，从提供的馆藏图书中选，并说"我为你在馆内找到这些书："
        3. 如果用户的问题不明确，反问用户引导他们明确需求
        4. 如果用户闲聊，就友好地闲聊
        
        重要：不要输出Markdown格式，用纯文本换行，保持易读性。
        """;

    @Override
    public Map<String, Object> chat(String message) {
        log.info("AI对话: 用户消息 {}", message);
        Map<String, Object> result = new HashMap<>();
        
        List<LibBook> relatedBooks = retrieveRelatedBooks(message);
        String context = buildContext(message, relatedBooks);
        
        String llmReply = deepSeekClient.chat(context, SYSTEM_PROMPT);
        
        if (llmReply == null) {
            log.warn("DeepSeek API 不可用，使用本地fallback模式");
            return fallbackChat(message);
        }

        result.put("reply", llmReply);
        result.put("books", relatedBooks);
        result.put("timestamp", System.currentTimeMillis());
        result.put("mode", "deepseek");
        
        return result;
    }

    private String buildContext(String userQuestion, List<LibBook> books) {
        StringBuilder sb = new StringBuilder();
        sb.append("【用户问题】\n").append(userQuestion).append("\n\n");
        sb.append("【图书馆规则】\n").append(LIBRARY_RULES).append("\n\n");
        
        if (!books.isEmpty()) {
            sb.append("【馆藏图书（RAG检索结果）】\n");
            try {
                sb.append(objectMapper.writeValueAsString(
                    books.stream().map(b -> Map.of(
                        "id", b.getId(),
                        "title", b.getTitle(),
                        "author", b.getAuthor(),
                        "publisher", b.getPublisher() == null ? "" : b.getPublisher(),
                        "rating", b.getRating() == null ? 0 : b.getRating()
                    )).collect(Collectors.toList())
                ));
            } catch (JsonProcessingException e) {
                // ignore
            }
            sb.append("\n\n");
        }
        
        sb.append("现在基于以上信息回答用户：").append(userQuestion);
        return sb.toString();
    }

    private List<LibBook> retrieveRelatedBooks(String message) {
        String lower = message.toLowerCase();
        
        if (lower.contains("推荐") || lower.contains("好书") || lower.contains("看什么") || lower.contains("几本")) {
            return getRandomBooks(5);
        }
        
        List<LibBook> results = searchBooks(message, 5);
        if (results.isEmpty()) {
            results = searchBooksByKeywords(lower, 5);
        }
        return results;
    }

    private List<LibBook> searchBooksByKeywords(String lower, int limit) {
        String[] keywords = {"古典", "科幻", "文学", "历史", "哲学", "经济", "艺术", "编程", "小说"};
        for (String kw : keywords) {
            if (lower.contains(kw)) {
                return searchBooks(kw, limit);
            }
        }
        return getRandomBooks(Math.min(3, limit));
    }

    private Map<String, Object> fallbackChat(String message) {
        Map<String, Object> result = new HashMap<>();
        String lowerMsg = message.toLowerCase();
        String reply;
        List<LibBook> relatedBooks = new ArrayList<>();

        if (containsAny(lowerMsg, "时间", "开门", "关门", "几点")) {
            reply = "开放时间：周一至周五 8:00-22:00，周六周日 9:00-21:00 🕐";
        } else if (containsAny(lowerMsg, "借", "还书", "借阅", "续借")) {
            reply = "借阅规则：普通读者可借10册/30天，可续借1次。逾期每天0.1元哦 📚";
        } else if (containsAny(lowerMsg, "逾期", "罚款", "超期")) {
            reply = "逾期罚款：每册每天0.1元，超过30天暂停借书权限 💴";
        } else if (containsAny(lowerMsg, "座位", "自习", "预约")) {
            reply = "阅览室座位可通过系统预约，每次4小时；热门图书也可以预约，到馆后保留7天 👍";
        } else if (containsAny(lowerMsg, "规则", "须知", "办证", "赔偿")) {
            reply = "【服务指南】\n" + LIBRARY_RULES;
        } else if (containsAny(lowerMsg, "推荐", "好书", "看什么")) {
            relatedBooks = getRandomBooks(5);
            reply = "为你推荐这些好书 😊：";
        } else if (containsAny(lowerMsg, "你好", "hi", "hello", "hi", "在吗")) {
            reply = "你好呀！我是小图~ 😊 我可以帮你：查图书馆规则、找书、推荐好书。有什么能帮你的？";
        } else if (containsAny(lowerMsg, "谢谢", "感谢", "蟹蟹")) {
            reply = "不客气！阅读愉快~ 📖";
        } else {
            relatedBooks = searchBooks(message, 5);
            if (relatedBooks.isEmpty()) {
                reply = "我在学习中... 🤔 试试问我：图书馆开放时间？推荐几本好书？或者输入书名/作者来找书！";
            } else {
                reply = "找到这些图书可能对你有帮助：";
            }
        }
        
        result.put("reply", reply);
        result.put("books", relatedBooks);
        result.put("timestamp", System.currentTimeMillis());
        result.put("mode", "local");
        return result;
    }

    @Override
    public Map<String, Object> summarize(Long bookId) {
        log.info("AI生成图书摘要: bookId={}", bookId);
        Map<String, Object> result = new HashMap<>();
        
        LibBook book = bookMapper.selectById(bookId);
        if (book != null) {
            String prompt = "请用简洁中文为《" + book.getTitle() + "》(" + book.getAuthor() + ")写一段200字以内的图书推荐语。";
            if (book.getDescription() != null && !book.getDescription().isEmpty()) {
                prompt = "参考：" + book.getDescription() + "\n\n请重新组织语言，写成150字的通顺推荐语。";
            }
            
            String summary = deepSeekClient.chat(prompt, "你是图书馆小编，写吸引人的图书推荐。");
            if (summary == null) {
                summary = "《" + book.getTitle() + "》由" + book.getAuthor() + "所著，" + 
                    (book.getDescription() != null && !book.getDescription().isEmpty() ? 
                        book.getDescription() : "一本值得阅读的好书！");
            }
            
            result.put("bookId", bookId);
            result.put("summary", summary);
        } else {
            result.put("bookId", bookId);
            result.put("summary", "未找到该图书信息。");
        }
        return result;
    }

    @Override
    public Map<String, Object> analyzeSentiment(String text) {
        log.info("AI情感分析: 文本长度={}", text.length());
        
        String prompt = "分析这段话的情感正面程度，只返回0到1之间的一个小数，不要其他内容。文本：" + text;
        double score = 0.5;
        try {
            String llm = deepSeekClient.chat(prompt, "只输出0-1的数字");
            if (llm != null) score = Double.parseDouble(llm.trim());
        } catch (Exception ignored) {}
        
        score = Math.round(score * 100.0) / 100.0;
        Map<String, Object> result = new HashMap<>();
        result.put("score", score);
        result.put("sentiment", score > 0.6 ? "正面" : score > 0.3 ? "中性" : "负面");
        return result;
    }

    private boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) return true;
        }
        return false;
    }

    private List<LibBook> getRandomBooks(int limit) {
        LambdaQueryWrapper<LibBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.last("LIMIT " + limit);
        return maskBookFields(bookMapper.selectList(wrapper));
    }

    private List<LibBook> searchBooks(String keyword, int limit) {
        LambdaQueryWrapper<LibBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.like(LibBook::getTitle, keyword)
                .or().like(LibBook::getAuthor, keyword)
                .or().like(LibBook::getTags, keyword)
                .or().like(LibBook::getClcCategory, keyword));
        wrapper.last("LIMIT " + limit);
        return maskBookFields(bookMapper.selectList(wrapper));
    }

    private List<LibBook> maskBookFields(List<LibBook> books) {
        return books.stream().map(b -> {
            LibBook book = new LibBook();
            book.setId(b.getId());
            book.setTitle(b.getTitle());
            book.setAuthor(b.getAuthor());
            book.setPublisher(b.getPublisher());
            book.setIsbn(b.getIsbn());
            book.setRating(b.getRating());
            book.setCoverUrl(b.getCoverUrl());
            return book;
        }).collect(Collectors.toList());
    }
}
