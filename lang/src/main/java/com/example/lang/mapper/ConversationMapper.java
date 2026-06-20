package com.example.lang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lang.entity.Conversation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 会话 Mapper。
 * <p>提供按用户查询会话列表的能力。</p>
 */
@Mapper
public interface ConversationMapper extends BaseMapper<Conversation> {

    /** 查询指定用户的所有会话，按更新时间降序排列 */
    @Select("SELECT * FROM conversation WHERE user_id = #{userId} ORDER BY updated_at DESC")
    List<Conversation> selectByUserId(Long userId);
}
