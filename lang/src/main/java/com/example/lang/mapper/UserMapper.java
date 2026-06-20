package com.example.lang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lang.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper。
 * <p>MyBatis-Plus BaseMapper 提供基础的 CRUD 方法，无需手写 SQL。</p>
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
