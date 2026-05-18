package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.entity.LibBook;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LibBookMapper extends BaseMapper<LibBook> {
    List<LibBook> searchByKeyword(@Param("keyword") String keyword, @Param("clcCategory") String clcCategory);
}
