package com.codex.pearlshop.persistence.mapper;

import com.codex.pearlshop.persistence.entity.SupportMessageEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SupportMessageMapper {

    @Select("""
            SELECT id, conversation_id, sender_type, sender_id, content, created_at
            FROM cs_message
            WHERE conversation_id = #{conversationId}
              AND id > #{afterId}
            ORDER BY id ASC
            LIMIT 200
            """)
    List<SupportMessageEntity> findAfterId(@Param("conversationId") Long conversationId,
                                           @Param("afterId") Long afterId);

    @Select("""
            SELECT id, conversation_id, sender_type, sender_id, content, created_at
            FROM (
                SELECT id, conversation_id, sender_type, sender_id, content, created_at
                FROM cs_message
                WHERE conversation_id = #{conversationId}
                ORDER BY id DESC
                LIMIT #{limit}
            ) recent_messages
            ORDER BY id ASC
            """)
    List<SupportMessageEntity> findLatest(@Param("conversationId") Long conversationId,
                                          @Param("limit") int limit);

    @Insert("""
            INSERT INTO cs_message (conversation_id, sender_type, sender_id, content, created_at)
            VALUES (#{conversationId}, #{senderType}, #{senderId}, #{content}, #{createdAt})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SupportMessageEntity entity);
}
