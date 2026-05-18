package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.entity.LibBook;
import com.library.entity.LibBookInstance;
import com.library.entity.LibReview;
import com.library.entity.SysDict;
import com.library.exception.BusinessException;
import com.library.mapper.LibBookInstanceMapper;
import com.library.mapper.LibBookMapper;
import com.library.mapper.LibReviewMapper;
import com.library.mapper.SysDictMapper;
import com.library.service.OpacService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OpacServiceImpl implements OpacService {

    private final LibBookMapper bookMapper;
    private final LibBookInstanceMapper bookInstanceMapper;
    private final LibReviewMapper reviewMapper;
    private final SysDictMapper dictMapper;

    @Override
    public Map<String, Object> search(String keyword, String clcCategory, int page, int size) {
        IPage<LibBook> pageResult = bookMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<LibBook>()
                        .and(keyword != null && !keyword.isEmpty(), wrapper ->
                                wrapper.like(LibBook::getTitle, keyword)
                                        .or().like(LibBook::getAuthor, keyword)
                                        .or().like(LibBook::getIsbn, keyword)
                        )
                        .eq(clcCategory != null && !clcCategory.isEmpty(),
                                LibBook::getClcCategory, clcCategory)
                        .orderByDesc(LibBook::getBorrowerCount)
        );
        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        result.put("page", pageResult.getCurrent());
        result.put("size", pageResult.getSize());
        return result;
    }

    @Override
    public Map<String, Object> getDetail(Long bookId) {
        LibBook book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BusinessException(404, "图书不存在");
        }
        Long availableCount = bookInstanceMapper.selectCount(
                new LambdaQueryWrapper<LibBookInstance>()
                        .eq(LibBookInstance::getBookId, bookId)
                        .eq(LibBookInstance::getStatus, "AVAILABLE")
        );
        List<LibReview> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<LibReview>()
                        .eq(LibReview::getBookId, bookId)
                        .eq(LibReview::getStatus, "APPROVED")
                        .orderByDesc(LibReview::getCreateTime)
        );
        Double avgRating = reviewMapper.avgRatingByBookId(bookId);
        List<LibBookInstance> allInstances = bookInstanceMapper.selectList(
                new LambdaQueryWrapper<LibBookInstance>()
                        .eq(LibBookInstance::getBookId, bookId)
        );
        Map<String, Object> result = new HashMap<>();
        result.put("book", book);
        result.put("availableCount", availableCount);
        result.put("totalInstances", allInstances.size());
        result.put("reviews", reviews);
        result.put("avgRating", avgRating != null ? avgRating : 0.0);
        return result;
    }

    @Override
    public List<Map<String, Object>> getHot() {
        List<LibBook> books = bookMapper.selectList(
                new LambdaQueryWrapper<LibBook>()
                        .orderByDesc(LibBook::getBorrowerCount)
                        .last("LIMIT 10")
        );
        return books.stream().map(this::bookToMap).collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getNew() {
        List<LibBook> books = bookMapper.selectList(
                new LambdaQueryWrapper<LibBook>()
                        .orderByDesc(LibBook::getCreateTime)
                        .last("LIMIT 10")
        );
        return books.stream().map(this::bookToMap).collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getCategories() {
        List<SysDict> dicts = dictMapper.selectList(
                new LambdaQueryWrapper<SysDict>()
                        .eq(SysDict::getDictType, "clc_category")
                        .orderByAsc(SysDict::getSortOrder)
        );
        return dicts.stream().map(d -> {
            Map<String, Object> m = new HashMap<>();
            m.put("code", d.getDictCode());
            m.put("value", d.getDictValue());
            return m;
        }).collect(Collectors.toList());
    }

    private Map<String, Object> bookToMap(LibBook book) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", book.getId());
        m.put("isbn", book.getIsbn());
        m.put("title", book.getTitle());
        m.put("author", book.getAuthor());
        m.put("publisher", book.getPublisher());
        m.put("coverUrl", book.getCoverUrl());
        m.put("availableQty", book.getAvailableQty());
        m.put("rating", book.getRating());
        m.put("borrowerCount", book.getBorrowerCount());
        return m;
    }
}
