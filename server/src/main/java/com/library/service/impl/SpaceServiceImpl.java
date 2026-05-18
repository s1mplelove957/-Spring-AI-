package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.entity.LibSeat;
import com.library.entity.LibSeatBooking;
import com.library.entity.SysUser;
import com.library.exception.BusinessException;
import com.library.mapper.LibSeatBookingMapper;
import com.library.mapper.LibSeatMapper;
import com.library.mapper.SysUserMapper;
import com.library.service.SpaceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SpaceServiceImpl implements SpaceService {

    private final LibSeatMapper seatMapper;
    private final LibSeatBookingMapper seatBookingMapper;
    private final SysUserMapper userMapper;

    @Override
    public List<LibSeat> getAvailableSeats(String roomName, LocalDate date, String timeSlot) {
        List<Long> bookedSeatIds = seatBookingMapper.selectList(
                new LambdaQueryWrapper<LibSeatBooking>()
                        .eq(LibSeatBooking::getBookingDate, date)
                        .eq(LibSeatBooking::getTimeSlot, timeSlot)
                        .eq(LibSeatBooking::getStatus, "BOOKED")
        ).stream().map(LibSeatBooking::getSeatId).collect(Collectors.toList());

        LambdaQueryWrapper<LibSeat> wrapper = new LambdaQueryWrapper<>();
        if (roomName != null && !roomName.isEmpty()) {
            wrapper.eq(LibSeat::getRoomName, roomName);
        }
        if (!bookedSeatIds.isEmpty()) {
            wrapper.notIn(LibSeat::getId, bookedSeatIds);
        }
        return seatMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LibSeatBooking bookSeat(String username, Long seatId, LocalDate date, String timeSlot) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        LibSeat seat = seatMapper.selectById(seatId);
        if (seat == null) {
            throw new BusinessException(404, "座位不存在");
        }

        Long existingBooking = seatBookingMapper.selectCount(
                new LambdaQueryWrapper<LibSeatBooking>()
                        .eq(LibSeatBooking::getUserId, user.getId())
                        .eq(LibSeatBooking::getBookingDate, date)
                        .eq(LibSeatBooking::getTimeSlot, timeSlot)
                        .eq(LibSeatBooking::getStatus, "BOOKED")
        );
        if (existingBooking > 0) {
            throw new BusinessException(400, "您在该时段已预约过座位");
        }

        Long conflictCount = seatBookingMapper.selectCount(
                new LambdaQueryWrapper<LibSeatBooking>()
                        .eq(LibSeatBooking::getSeatId, seatId)
                        .eq(LibSeatBooking::getBookingDate, date)
                        .eq(LibSeatBooking::getTimeSlot, timeSlot)
                        .eq(LibSeatBooking::getStatus, "BOOKED")
        );
        if (conflictCount > 0) {
            throw new BusinessException(400, "该座位已被预约");
        }

        LibSeatBooking booking = new LibSeatBooking();
        booking.setUserId(user.getId());
        booking.setSeatId(seatId);
        booking.setBookingDate(date);
        booking.setTimeSlot(timeSlot);
        booking.setStatus("BOOKED");
        booking.setCreateTime(LocalDateTime.now());
        seatBookingMapper.insert(booking);
        log.info("用户 {} 预约座位 {} 成功", username, seatId);
        return booking;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelBooking(Long bookingId) {
        LibSeatBooking booking = seatBookingMapper.selectById(bookingId);
        if (booking == null) {
            throw new BusinessException(404, "预约记录不存在");
        }
        if (!"BOOKED".equals(booking.getStatus())) {
            throw new BusinessException(400, "当前状态不可取消");
        }
        booking.setStatus("CANCELLED");
        seatBookingMapper.updateById(booking);
        log.info("预约 {} 已取消", bookingId);
    }

    @Override
    public List<LibSeatBooking> getUserBookings(String username) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return seatBookingMapper.selectList(
                new LambdaQueryWrapper<LibSeatBooking>()
                        .eq(LibSeatBooking::getUserId, user.getId())
                        .orderByDesc(LibSeatBooking::getCreateTime)
        );
    }

    @Override
    public List<String> getRooms() {
        return seatMapper.selectList(
                new LambdaQueryWrapper<LibSeat>()
                        .select(LibSeat::getRoomName)
                        .groupBy(LibSeat::getRoomName)
        ).stream().map(LibSeat::getRoomName).collect(Collectors.toList());
    }

    public List<java.util.Map<String, Object>> getRoomList() {
        return seatMapper.selectList(
                new LambdaQueryWrapper<LibSeat>()
                        .select(LibSeat::getRoomName)
                        .groupBy(LibSeat::getRoomName)
        ).stream().map(s -> {
            java.util.Map<String, Object> m = new java.util.HashMap<>();
            m.put("id", s.getId());
            m.put("name", s.getRoomName());
            return m;
        }).collect(Collectors.toList());
    }

    @Override
    public List<LibSeat> getAllSeats(Long roomId) {
        LambdaQueryWrapper<LibSeat> wrapper = new LambdaQueryWrapper<>();
        if (roomId != null) {
            wrapper.eq(LibSeat::getId, roomId);
        }
        return seatMapper.selectList(wrapper);
    }

    @Override
    public List<LibSeatBooking> getAllBookings() {
        return seatBookingMapper.selectList(
                new LambdaQueryWrapper<LibSeatBooking>()
                        .orderByDesc(LibSeatBooking::getCreateTime)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LibSeat saveSeat(LibSeat seat) {
        if (seat.getId() != null) {
            seatMapper.updateById(seat);
        } else {
            seat.setStatus("AVAILABLE");
            seat.setCreateTime(LocalDateTime.now());
            seatMapper.insert(seat);
        }
        return seat;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSeat(Long seatId) {
        seatMapper.deleteById(seatId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRoom(String name, Integer floor, String description) {
        Long exists = seatMapper.selectCount(
                new LambdaQueryWrapper<LibSeat>().eq(LibSeat::getRoomName, name)
        );
        if (exists == 0) {
            LibSeat seat = new LibSeat();
            seat.setRoomName(name);
            seat.setSeatNo("ROOM-" + name);
            seat.setFloor(String.valueOf(floor));
            seat.setStatus("AVAILABLE");
            seat.setCreateTime(LocalDateTime.now());
            seatMapper.insert(seat);
        }
    }
}
