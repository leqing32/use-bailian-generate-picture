package com.example.lang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lang.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 消息 Mapper。
 * <p>按会话 ID 查询消息历史，以及批量保存消息。</p>
 */
@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    /** 查询指定会话的所有消息，按创建时间升序排列 */
    @Select("SELECT * FROM message WHERE conversation_id = #{conversationId} ORDER BY created_at ASC")
    List<Message> selectByConversationId(Long conversationId);

    /** 查询指定会话最近的 N 条消息 */
    @Select("SELECT * FROM message WHERE conversation_id = #{conversationId} ORDER BY created_at DESC LIMIT #{limit}")
    List<Message> selectRecentByConversationId(Long conversationId, int limit);
}
