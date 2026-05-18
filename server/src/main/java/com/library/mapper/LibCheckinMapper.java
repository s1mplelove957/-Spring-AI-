package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.entity.LibCheckin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LibCheckinMapper extends BaseMapper<LibCheckin> {
    Integer countByUserId(@Param("userId") Long userId);
}
