package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.entity.LibBorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LibBorrowRecordMapper extends BaseMapper<LibBorrowRecord> {
    Integer countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);
}
