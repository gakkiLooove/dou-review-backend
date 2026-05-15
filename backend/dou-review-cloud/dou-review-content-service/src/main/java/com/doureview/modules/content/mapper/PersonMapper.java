package com.doureview.modules.content.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.doureview.modules.content.entity.Person;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PersonMapper extends BaseMapper<Person> {
}
