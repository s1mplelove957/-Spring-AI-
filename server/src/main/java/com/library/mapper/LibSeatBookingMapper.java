package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.entity.LibSeatBooking;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface LibSeatBookingMapper extends BaseMapper<LibSeatBooking> {
    List<Map<String, Object>> selectSeatBookingsWithSeatInfo(@Param("userId") Long userId,
                                                             @Param("status") String status);
}
