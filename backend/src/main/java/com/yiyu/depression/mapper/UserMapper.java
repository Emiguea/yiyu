package com.yiyu.depression.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yiyu.depression.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
