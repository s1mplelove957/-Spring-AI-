package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.dto.request.BorrowRequest;
import com.library.entity.*;
import com.library.exception.BusinessException;
import com.library.mapper.*;
import com.library.service.CirculationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CirculationServiceImpl implements CirculationService {

    private final LibBorrowRecordMapper borrowRecordMapper;
    private final LibBookInstanceMapper bookInstanceMapper;
    private final LibBookMapper bookMapper;
    private final SysUserMapper userMapper;
    private final LibFineMapper fineMapper;
    private final LibReservationMapper reservationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> borrow(String username, BorrowRequest request) {
        SysUser actingUser = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (actingUser == null) throw new BusinessException(404, "用户不存在");

        SysUser user = actingUser;
        if (request.getUserId() != null
                && ("ADMIN".equals(actingUser.getRole()) || "CIRCULATION".equals(actingUser.getRole()))) {
            user = userMapper.selectById(request.getUserId());
        }
        if (user == null) throw new BusinessException(404, "用户不存在");
        if (user.getCreditScore() == null || user.getCreditScore() < 60) {
            throw new BusinessException(400, "信用分不足60，无法借书");
        }
        if (request.getInstanceId() == null && request.getBookId() != null) {
            LibBookInstance availableInstance = bookInstanceMapper.selectOne(
                    new LambdaQueryWrapper<LibBookInstance>()
                            .eq(LibBookInstance::getBookId, request.getBookId())
                            .eq(LibBookInstance::getStatus, "AVAILABLE")
                            .last("LIMIT 1")
            );
            if (availableInstance == null) throw new BusinessException(400, "该图书暂无可借副本");
            request.setInstanceId(availableInstance.getId());
        }
        if (request.getInstanceId() == null) {
            throw new BusinessException(400, "请提供图书实例ID或图书ID");
        }
        LibBookInstance instance = bookInstanceMapper.selectById(request.getInstanceId());
        if (instance == null) throw new BusinessException(404, "图书实例不存在");
        if (!"AVAILABLE".equals(instance.getStatus())) throw new BusinessException(400, "该图书实例不可借");

        Integer currentBorrowCount = borrowRecordMapper.countByUserIdAndStatus(user.getId(), "BORROWING");
        if (currentBorrowCount != null && currentBorrowCount >= 5) {
            throw new BusinessException(400, "已达最大借阅数量（5本），无法继续借书");
        }
        LibBook book = bookMapper.selectById(instance.getBookId());
        if (book == null) throw new BusinessException(404, "图书不存在");
        if (book.getAvailableQty() == null || book.getAvailableQty() <= 0) {
            throw new BusinessException(400, "该图书暂无库存");
        }
        LocalDateTime now = LocalDateTime.now();
        LibBorrowRecord record = new LibBorrowRecord();
        record.setUserId(user.getId());
        record.setInstanceId(request.getInstanceId());
        record.setBookId(instance.getBookId());
        record.setBorrowTime(now);
        record.setDueTime(now.plusDays(30));
        record.setRenewCount(0);
        record.setStatus("BORROWING");
        record.setCreateTime(now);
        borrowRecordMapper.insert(record);
        instance.setStatus("BORROWED");
        bookInstanceMapper.updateById(instance);
        book.setAvailableQty(book.getAvailableQty() - 1);
        book.setBorrowerCount(book.getBorrowerCount() != null ? book.getBorrowerCount() + 1 : 1);
        bookMapper.updateById(book);
        user.setPoints(user.getPoints() != null ? user.getPoints() + 1 : 1);
        userMapper.updateById(user);
        log.info("用户 {} 借阅图书实例 {} 成功", username, request.getInstanceId());

        Map<String, Object> result = new HashMap<>();
        result.put("recordId", record.getId());
        result.put("dueTime", record.getDueTime());
        result.put("bookTitle", book.getTitle());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LibBorrowRecord returnBook(Long instanceId) {
        LibBorrowRecord record = borrowRecordMapper.selectOne(
                new LambdaQueryWrapper<LibBorrowRecord>()
                        .eq(LibBorrowRecord::getInstanceId, instanceId)
                        .eq(LibBorrowRecord::getStatus, "BORROWING")
                        .orderByDesc(LibBorrowRecord::getCreateTime)
                        .last("LIMIT 1")
        );
        if (record == null) throw new BusinessException(404, "未找到对应的借阅记录");
        LocalDateTime now = LocalDateTime.now();
        record.setReturnTime(now);
        record.setStatus("RETURNED");
        borrowRecordMapper.updateById(record);
        LibBookInstance instance = bookInstanceMapper.selectById(instanceId);
        if (instance != null) {
            instance.setStatus("AVAILABLE");
            bookInstanceMapper.updateById(instance);
        }
        if (record.getBookId() != null) {
            LibBook book = bookMapper.selectById(record.getBookId());
            if (book != null) {
                book.setAvailableQty(book.getAvailableQty() != null ? book.getAvailableQty() + 1 : 1);
                bookMapper.updateById(book);
            }
        }
        long overdueDays = ChronoUnit.DAYS.between(record.getDueTime(), now);
        if (overdueDays > 0) {
            LibFine fine = new LibFine();
            fine.setUserId(record.getUserId());
            fine.setBorrowRecordId(record.getId());
            fine.setAmount(BigDecimal.valueOf(overdueDays * 0.5));
            fine.setPaid(false);
            fine.setCreateTime(now);
            fineMapper.insert(fine);
            SysUser user = userMapper.selectById(record.getUserId());
            if (user != null) {
                int deduction = (int) (overdueDays * 2);
                user.setCreditScore(Math.max(0, (user.getCreditScore() != null ? user.getCreditScore() : 100) - deduction));
                userMapper.updateById(user);
            }
            log.info("用户 {} 逾期 {} 天，产生罚款 {}", record.getUserId(), overdueDays, fine.getAmount());
        }
        log.info("归还图书实例 {} 成功", instanceId);
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LibBorrowRecord renewBook(Long borrowRecordId) {
        LibBorrowRecord record = borrowRecordMapper.selectById(borrowRecordId);
        if (record == null) throw new BusinessException(404, "借阅记录不存在");
        if (!"BORROWING".equals(record.getStatus())) throw new BusinessException(400, "当前状态不可续借");
        if (record.getRenewCount() != null && record.getRenewCount() >= 2) {
            throw new BusinessException(400, "已达到最大续借次数（2次）");
        }
        record.setDueTime(record.getDueTime().plusDays(30));
        record.setRenewCount(record.getRenewCount() != null ? record.getRenewCount() + 1 : 1);
        borrowRecordMapper.updateById(record);
        log.info("借阅记录 {} 续借成功", borrowRecordId);
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> reserve(String username, Long bookId) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) throw new BusinessException(404, "用户不存在");
        LibBook book = bookMapper.selectById(bookId);
        if (book == null) throw new BusinessException(404, "图书不存在");
        Long existingReservation = reservationMapper.selectCount(
                new LambdaQueryWrapper<LibReservation>()
                        .eq(LibReservation::getUserId, user.getId())
                        .eq(LibReservation::getBookId, bookId)
                        .eq(LibReservation::getStatus, "PENDING")
        );
        if (existingReservation > 0) throw new BusinessException(400, "您已预约过该图书");
        if (book.getAvailableQty() != null && book.getAvailableQty() > 0) {
            throw new BusinessException(400, "该图书尚有库存，无需预约");
        }
        LibReservation reservation = new LibReservation();
        reservation.setUserId(user.getId());
        reservation.setBookId(bookId);
        reservation.setStatus("PENDING");
        reservation.setNotifyStatus(0);
        reservation.setCreateTime(LocalDateTime.now());
        reservationMapper.insert(reservation);
        log.info("用户 {} 预约图书 {} 成功", username, bookId);
        Map<String, Object> result = new HashMap<>();
        result.put("reservationId", reservation.getId());
        result.put("bookTitle", book.getTitle());
        return result;
    }

    @Override
    public List<Map<String, Object>> getFines(String username) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) throw new BusinessException(404, "用户不存在");
        List<LibFine> fines = fineMapper.selectList(
                new LambdaQueryWrapper<LibFine>()
                        .eq(LibFine::getUserId, user.getId())
                        .orderByDesc(LibFine::getCreateTime)
        );
        return fines.stream().map(f -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", f.getId());
            m.put("amount", f.getAmount());
            m.put("paid", f.getPaid());
            m.put("payTime", f.getPayTime());
            m.put("createTime", f.getCreateTime());
            return m;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payFine(Long fineId) {
        LibFine fine = fineMapper.selectById(fineId);
        if (fine == null) throw new BusinessException(404, "罚款记录不存在");
        if (fine.getPaid()) throw new BusinessException(400, "该罚款已支付");
        fine.setPaid(true);
        fine.setPayTime(LocalDateTime.now());
        fineMapper.updateById(fine);
        log.info("罚款 {} 支付成功", fineId);
    }

    @Override
    public List<Map<String, Object>> getRecords(String username) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) throw new BusinessException(404, "用户不存在");
        List<LibBorrowRecord> records = borrowRecordMapper.selectList(
                new LambdaQueryWrapper<LibBorrowRecord>()
                        .eq(LibBorrowRecord::getUserId, user.getId())
                        .orderByDesc(LibBorrowRecord::getCreateTime)
        );
        return records.stream().map(r -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getId());
            m.put("instanceId", r.getInstanceId());
            m.put("bookId", r.getBookId());
            m.put("borrowTime", r.getBorrowTime());
            m.put("dueTime", r.getDueTime());
            m.put("returnTime", r.getReturnTime());
            m.put("renewCount", r.getRenewCount());
            m.put("status", r.getStatus());
            if (r.getBookId() != null) {
                LibBook book = bookMapper.selectById(r.getBookId());
                if (book != null) {
                    m.put("bookTitle", book.getTitle());
                    m.put("bookAuthor", book.getAuthor());
                }
            }
            return m;
        }).collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getPendingReservations() {
        List<LibReservation> reservations = reservationMapper.selectList(
                new LambdaQueryWrapper<LibReservation>()
                        .eq(LibReservation::getStatus, "PENDING")
                        .orderByDesc(LibReservation::getCreateTime)
        );
        return reservations.stream().map(r -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getId());
            m.put("userId", r.getUserId());
            m.put("bookId", r.getBookId());
            m.put("status", r.getStatus());
            m.put("createTime", r.getCreateTime());
            if (r.getUserId() != null) {
                SysUser user = userMapper.selectById(r.getUserId());
                if (user != null) {
                    m.put("userName", user.getUsername());
                }
            }
            if (r.getBookId() != null) {
                LibBook book = bookMapper.selectById(r.getBookId());
                if (book != null) {
                    m.put("bookTitle", book.getTitle());
                }
            }
            return m;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void fulfillReservation(Long reservationId) {
        LibReservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) throw new BusinessException(404, "预约记录不存在");
        if (!"PENDING".equals(reservation.getStatus())) throw new BusinessException(400, "当前状态无法确认借出");

        LibBookInstance instance = bookInstanceMapper.selectOne(
                new LambdaQueryWrapper<LibBookInstance>()
                        .eq(LibBookInstance::getBookId, reservation.getBookId())
                        .eq(LibBookInstance::getStatus, "AVAILABLE")
        );
        if (instance == null) throw new BusinessException(400, "暂无可用图书实例");

        BorrowRequest borrowRequest = new BorrowRequest();
        borrowRequest.setUserId(reservation.getUserId());
        borrowRequest.setInstanceId(instance.getId());
        
        SysUser user = userMapper.selectById(reservation.getUserId());
        if (user != null) {
            borrow(user.getUsername(), borrowRequest);
        }

        reservation.setStatus("FULFILLED");
        reservation.setUpdateTime(LocalDateTime.now());
        reservationMapper.updateById(reservation);
        log.info("预约 {} 已确认借出", reservationId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelReservation(Long reservationId) {
        LibReservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) throw new BusinessException(404, "预约记录不存在");
        if (!"PENDING".equals(reservation.getStatus())) throw new BusinessException(400, "当前状态无法取消");

        reservation.setStatus("CANCELLED");
        reservation.setUpdateTime(LocalDateTime.now());
        reservationMapper.updateById(reservation);
        log.info("预约 {} 已取消", reservationId);
    }
}
