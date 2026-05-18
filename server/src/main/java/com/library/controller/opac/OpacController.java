package com.library.controller.opac;

import com.library.dto.response.Result;
import com.library.service.OpacService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/opac")
public class OpacController {

    private final OpacService opacService;

    @GetMapping("/search")
    public Result<Map<String, Object>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String clcCategory,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> result = opacService.search(keyword, clcCategory, page, size);
        return Result.success(result);
    }

    @GetMapping("/detail/{bookId}")
    public Result<Map<String, Object>> getDetail(@PathVariable Long bookId) {
        Map<String, Object> detail = opacService.getDetail(bookId);
        return Result.success(detail);
    }

    @GetMapping("/hot")
    public Result<List<Map<String, Object>>> getHot() {
        List<Map<String, Object>> hot = opacService.getHot();
        return Result.success(hot);
    }

    @GetMapping("/new")
    public Result<List<Map<String, Object>>> getNew() {
        List<Map<String, Object>> newBooks = opacService.getNew();
        return Result.success(newBooks);
    }

    @GetMapping("/categories")
    public Result<List<Map<String, Object>>> getCategories() {
        List<Map<String, Object>> categories = opacService.getCategories();
        return Result.success(categories);
    }
}
