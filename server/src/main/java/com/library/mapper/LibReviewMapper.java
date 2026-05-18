package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.entity.LibReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LibReviewMapper extends BaseMapper<LibReview> {
    Double avgRatingByBookId(@Param("bookId") Long bookId);
}
