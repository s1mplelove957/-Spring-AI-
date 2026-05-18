package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.dto.request.KnowledgeDocRequest;
import com.library.entity.*;
import com.library.exception.BusinessException;
import com.library.mapper.*;
import com.library.service.AdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final LibBookMapper bookMapper;
    private final SysUserMapper userMapper;
    private final LibBorrowRecordMapper borrowRecordMapper;
    private final LibFineMapper fineMapper;
    private final LibBookInstanceMapper bookInstanceMapper;
    private final LibKnowledgeDocMapper knowledgeDocMapper;
    private final LibTicketMapper ticketMapper;
    private final LibReviewMapper reviewMapper;
    private final SysDictMapper dictMapper;
    private final SysConfigMapper configMapper;
    private final SysRolePermissionMapper rolePermissionMapper;

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalBooks", bookMapper.selectCount(null));
        stats.put("totalUsers", userMapper.selectCount(null));
        stats.put("totalBorrowings", borrowRecordMapper.selectCount(null));
        Long overdueCount = borrowRecordMapper.selectCount(
                new LambdaQueryWrapper<LibBorrowRecord>()
                        .eq(LibBorrowRecord::getStatus, "BORROWING")
                        .lt(LibBorrowRecord::getDueTime, LocalDateTime.now())
        );
        stats.put("overdueCount", overdueCount);
        Long activeBorrowings = borrowRecordMapper.selectCount(
                new LambdaQueryWrapper<LibBorrowRecord>()
                        .eq(LibBorrowRecord::getStatus, "BORROWING")
        );
        stats.put("activeBorrowings", activeBorrowings);
        Long totalFines = fineMapper.selectCount(
                new LambdaQueryWrapper<LibFine>().eq(LibFine::getPaid, false)
        );
        stats.put("unpaidFines", totalFines);
        Long availableInstances = bookInstanceMapper.selectCount(
                new LambdaQueryWrapper<LibBookInstance>().eq(LibBookInstance::getStatus, "AVAILABLE")
        );
        stats.put("availableInstances", availableInstances);

        LocalDateTime todayStart = LocalDateTime.now().toLocalDate().atStartOfDay();
        Long todayBorrows = borrowRecordMapper.selectCount(
                new LambdaQueryWrapper<LibBorrowRecord>()
                        .ge(LibBorrowRecord::getCreateTime, todayStart)
        );
        stats.put("todayBorrows", todayBorrows);

        stats.put("borrowTrend", getBorrowTrend());
        stats.put("categoryDistribution", getCategoryDistribution());
        stats.put("recentActivities", getRecentActivities());
        stats.put("topBooks", getTopBooks());

        log.info("管理员获取仪表盘统计信息");
        return stats;
    }

    @Override
    public List<Map<String, Object>> getBorrowTrend() {
        List<Map<String, Object>> trend = new ArrayList<>();
        String[] weekDays = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        for (int i = 6; i >= 0; i--) {
            LocalDateTime dateTime = LocalDateTime.now().minusDays(i);
            LocalDateTime start = dateTime.toLocalDate().atStartOfDay();
            LocalDateTime end = dateTime.toLocalDate().plusDays(1).atStartOfDay();
            
            Long count = borrowRecordMapper.selectCount(
                    new LambdaQueryWrapper<LibBorrowRecord>()
                            .ge(LibBorrowRecord::getCreateTime, start)
                            .lt(LibBorrowRecord::getCreateTime, end)
            );
            
            Map<String, Object> point = new HashMap<>();
            point.put("date", weekDays[dateTime.getDayOfWeek().getValue() - 1]);
            point.put("count", count);
            trend.add(point);
        }
        return trend;
    }

    public List<Map<String, Object>> getCategoryDistribution() {
        List<Map<String, Object>> distribution = new ArrayList<>();
        Map<String, String> categoryMap = new HashMap<>();
        categoryMap.put("文学", "文学");
        categoryMap.put("科技", "科技");
        categoryMap.put("历史", "历史");
        categoryMap.put("哲学", "哲学");
        categoryMap.put("艺术", "艺术");
        
        for (Map.Entry<String, String> entry : categoryMap.entrySet()) {
            Long count = bookMapper.selectCount(
                    new LambdaQueryWrapper<LibBook>()
                            .like(LibBook::getClcCategory, entry.getKey())
            );
            if (count > 0) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", entry.getValue());
                item.put("value", count);
                distribution.add(item);
            }
        }
        
        Long otherCount = bookMapper.selectCount(
                new LambdaQueryWrapper<LibBook>()
                        .notLike(LibBook::getClcCategory, "文学")
                        .notLike(LibBook::getClcCategory, "科技")
                        .notLike(LibBook::getClcCategory, "历史")
                        .notLike(LibBook::getClcCategory, "哲学")
                        .notLike(LibBook::getClcCategory, "艺术")
        );
        if (otherCount > 0) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", "其他");
            item.put("value", otherCount);
            distribution.add(item);
        }
        
        return distribution;
    }

    public List<Map<String, Object>> getRecentActivities() {
        List<Map<String, Object>> activities = new ArrayList<>();
        List<LibBorrowRecord> records = borrowRecordMapper.selectList(
                new LambdaQueryWrapper<LibBorrowRecord>()
                        .orderByDesc(LibBorrowRecord::getCreateTime)
                        .last("LIMIT 10")
        );
        
        for (LibBorrowRecord record : records) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", record.getId());
            LibBook book = bookMapper.selectById(record.getBookId());
            SysUser user = userMapper.selectById(record.getUserId());
            String bookName = book != null ? book.getTitle() : "未知图书";
            String userName = user != null ? user.getUsername() : "未知用户";
            String status = "BORROWING".equals(record.getStatus()) ? "借阅" : "归还";
            item.put("message", userName + status + "了《" + bookName + "》");
            item.put("type", record.getStatus());
            item.put("createdAt", record.getCreateTime());
            activities.add(item);
        }
        
        return activities;
    }

    public List<Map<String, Object>> getTopBooks() {
        List<Map<String, Object>> topBooks = new ArrayList<>();
        List<LibBook> books = bookMapper.selectList(
                new LambdaQueryWrapper<LibBook>()
                        .orderByDesc(LibBook::getBorrowerCount)
                        .last("LIMIT 10")
        );
        
        for (LibBook book : books) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", book.getId());
            item.put("title", book.getTitle());
            item.put("borrowCount", book.getBorrowerCount());
            topBooks.add(item);
        }
        
        return topBooks;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> addBook(Map<String, Object> request) {
        LibBook book = new LibBook();
        book.setIsbn((String) request.get("isbn"));
        book.setTitle((String) request.get("title"));
        book.setAuthor((String) request.get("author"));
        book.setPublisher((String) request.get("publisher"));
        book.setPublishYear((String) request.get("publishYear"));
        book.setClcCategory((String) request.get("clcCategory"));
        book.setTags((String) request.get("tags"));
        book.setDescription((String) request.get("description"));
        book.setTotalQty(request.get("totalQty") != null ? Integer.valueOf(request.get("totalQty").toString()) : 1);
        book.setAvailableQty(book.getTotalQty());
        book.setBorrowerCount(0);
        book.setCreateTime(LocalDateTime.now());
        bookMapper.insert(book);
        log.info("管理员新增图书: {}", book.getTitle());

        Map<String, Object> result = new HashMap<>();
        result.put("id", book.getId());
        result.put("title", book.getTitle());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBook(Map<String, Object> request) {
        Long id = Long.valueOf(request.get("id").toString());
        LibBook existing = bookMapper.selectById(id);
        if (existing == null) throw new BusinessException(404, "图书不存在");
        if (request.containsKey("title")) existing.setTitle((String) request.get("title"));
        if (request.containsKey("author")) existing.setAuthor((String) request.get("author"));
        if (request.containsKey("publisher")) existing.setPublisher((String) request.get("publisher"));
        if (request.containsKey("isbn")) existing.setIsbn((String) request.get("isbn"));
        if (request.containsKey("clcCategory")) existing.setClcCategory((String) request.get("clcCategory"));
        if (request.containsKey("tags")) existing.setTags((String) request.get("tags"));
        if (request.containsKey("description")) existing.setDescription((String) request.get("description"));
        if (request.containsKey("totalQty")) existing.setTotalQty(Integer.valueOf(request.get("totalQty").toString()));
        existing.setUpdateTime(LocalDateTime.now());
        bookMapper.updateById(existing);
        log.info("管理员更新图书: {}", existing.getTitle());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBook(Long id) {
        LibBook book = bookMapper.selectById(id);
        if (book == null) throw new BusinessException(404, "图书不存在");
        Long activeBorrows = borrowRecordMapper.selectCount(
                new LambdaQueryWrapper<LibBorrowRecord>()
                        .eq(LibBorrowRecord::getBookId, id)
                        .eq(LibBorrowRecord::getStatus, "BORROWING")
        );
        if (activeBorrows > 0) throw new BusinessException(400, "该图书有正在借出的记录，无法删除");
        bookMapper.deleteById(id);
        bookInstanceMapper.delete(new LambdaQueryWrapper<LibBookInstance>().eq(LibBookInstance::getBookId, id));
        log.info("管理员删除图书: {}", id);
    }

    @Override
    public Map<String, Object> listBooks(int page, int size, String keyword) {
        LambdaQueryWrapper<LibBook> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(LibBook::getTitle, keyword).or().like(LibBook::getAuthor, keyword);
        }
        wrapper.orderByDesc(LibBook::getCreateTime);
        IPage<LibBook> pageResult = bookMapper.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        result.put("page", pageResult.getCurrent());
        result.put("size", pageResult.getSize());
        return result;
    }

    @Override
    public Map<String, Object> listReaders(int page, int size, String keyword) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getRole, "READER");
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getRealName, keyword)
                    .or().like(SysUser::getPhone, keyword));
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        IPage<SysUser> pageResult = userMapper.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        result.put("page", pageResult.getCurrent());
        result.put("size", pageResult.getSize());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateReaderCredit(Long id, Integer creditScore) {
        SysUser user = userMapper.selectById(id);
        if (user == null) throw new BusinessException(404, "用户不存在");
        user.setCreditScore(creditScore);
        userMapper.updateById(user);
        log.info("管理员更新读者 {} 信用分为 {}", id, creditScore);
    }

    @Override
    public Map<String, Object> listTickets(int page, int size, String status) {
        LambdaQueryWrapper<LibTicket> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(LibTicket::getStatus, status);
        }
        wrapper.orderByDesc(LibTicket::getCreateTime);
        IPage<LibTicket> pageResult = ticketMapper.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        result.put("page", pageResult.getCurrent());
        result.put("size", pageResult.getSize());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processTicket(Long id, Map<String, String> request) {
        LibTicket ticket = ticketMapper.selectById(id);
        if (ticket == null) throw new BusinessException(404, "工单不存在");
        ticket.setReplyContent(request.get("reply"));
        ticket.setStatus(request.get("status"));
        ticket.setUpdateTime(LocalDateTime.now());
        ticketMapper.updateById(ticket);
        log.info("管理员处理工单 {}: status={}", id, request.get("status"));
    }

    @Override
    public Map<String, Object> listReviews(int page, int size, String status) {
        LambdaQueryWrapper<LibReview> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(LibReview::getStatus, status);
        }
        wrapper.orderByDesc(LibReview::getCreateTime);
        IPage<LibReview> pageResult = reviewMapper.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        result.put("page", pageResult.getCurrent());
        result.put("size", pageResult.getSize());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveReview(Long id) {
        LibReview review = reviewMapper.selectById(id);
        if (review == null) throw new BusinessException(404, "书评不存在");
        review.setStatus("APPROVED");
        reviewMapper.updateById(review);
        log.info("书评 {} 审核通过", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectReview(Long id) {
        LibReview review = reviewMapper.selectById(id);
        if (review == null) throw new BusinessException(404, "书评不存在");
        review.setStatus("REJECTED");
        reviewMapper.updateById(review);
        log.info("书评 {} 审核不通过", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> addKnowledge(KnowledgeDocRequest request) {
        LibKnowledgeDoc doc = new LibKnowledgeDoc();
        doc.setDocName(request.getDocName());
        doc.setDocType(request.getDocType());
        doc.setContent(request.getContent());
        doc.setStatus("COMPLETED");
        doc.setCreateTime(LocalDateTime.now());
        knowledgeDocMapper.insert(doc);
        log.info("管理员新增知识文档: {}", doc.getDocName());
        Map<String, Object> result = new HashMap<>();
        result.put("id", String.valueOf(doc.getId()));
        result.put("docName", doc.getDocName());
        return result;
    }

    @Override
    public Map<String, Object> listKnowledge(int page, int size, String docType) {
        LambdaQueryWrapper<LibKnowledgeDoc> wrapper = new LambdaQueryWrapper<>();
        if (docType != null && !docType.isEmpty()) {
            wrapper.eq(LibKnowledgeDoc::getDocType, docType);
        }
        wrapper.orderByDesc(LibKnowledgeDoc::getCreateTime);
        IPage<LibKnowledgeDoc> pageResult = knowledgeDocMapper.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        result.put("page", pageResult.getCurrent());
        result.put("size", pageResult.getSize());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteKnowledge(Long id) {
        LibKnowledgeDoc doc = knowledgeDocMapper.selectById(id);
        if (doc == null) throw new BusinessException(404, "知识文档不存在");
        knowledgeDocMapper.deleteById(id);
        log.info("管理员删除知识文档: {}", id);
    }

    @Override
    public List<Map<String, Object>> getDicts(String dictType) {
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        if (dictType != null && !dictType.isEmpty()) {
            wrapper.eq(SysDict::getDictType, dictType);
        }
        wrapper.orderByAsc(SysDict::getSortOrder);
        return dictMapper.selectList(wrapper).stream().map(d -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", d.getId());
            m.put("dictType", d.getDictType());
            m.put("dictCode", d.getDictCode());
            m.put("dictValue", d.getDictValue());
            m.put("sortOrder", d.getSortOrder());
            m.put("status", d.getStatus());
            return m;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> addDict(Map<String, Object> request) {
        SysDict dict = new SysDict();
        dict.setDictType((String) request.get("dictType"));
        dict.setDictCode((String) request.get("dictCode"));
        dict.setDictValue((String) request.get("dictValue"));
        dict.setSortOrder(request.get("sortOrder") != null ? Integer.valueOf(request.get("sortOrder").toString()) : 0);
        dict.setStatus(1);
        dictMapper.insert(dict);
        Map<String, Object> result = new HashMap<>();
        result.put("id", dict.getId());
        return result;
    }

    @Override
    public List<Map<String, Object>> getConfigs() {
        return configMapper.selectList(null).stream().map(c -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", c.getId());
            m.put("configKey", c.getConfigKey());
            m.put("configValue", c.getConfigValue());
            m.put("description", c.getDescription());
            return m;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConfigs(List<Map<String, Object>> configList) {
        for (Map<String, Object> item : configList) {
            Long id = Long.valueOf(item.get("id").toString());
            SysConfig config = configMapper.selectById(id);
            if (config != null && item.containsKey("configValue")) {
                config.setConfigValue((String) item.get("configValue"));
                configMapper.updateById(config);
            }
        }
        log.info("管理员更新系统配置");
    }

    @Override
    public List<Map<String, Object>> getPermissions() {
        return rolePermissionMapper.selectList(null).stream().map(p -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", p.getId());
            m.put("role", p.getRoleCode());
            m.put("resource", p.getPermissionKey());
            m.put("enabled", true);
            return m;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePermission(Map<String, Object> request) {
        String role = (String) request.get("role");
        String resource = (String) request.get("resource");
        Boolean enabled = (Boolean) request.get("enabled");

        LambdaQueryWrapper<SysRolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRolePermission::getRoleCode, role)
               .eq(SysRolePermission::getPermissionKey, resource);

        if (enabled) {
            if (rolePermissionMapper.selectCount(wrapper) == 0) {
                SysRolePermission rp = new SysRolePermission();
                rp.setRoleCode(role);
                rp.setPermissionKey(resource);
                rolePermissionMapper.insert(rp);
            }
        } else {
            rolePermissionMapper.delete(wrapper);
        }
        log.info("管理员更新权限: role={}, resource={}, enabled={}", role, resource, enabled);
    }
}
