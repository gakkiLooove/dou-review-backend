package com.doureview.modules.review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doureview.modules.review.entity.Review;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {
}
