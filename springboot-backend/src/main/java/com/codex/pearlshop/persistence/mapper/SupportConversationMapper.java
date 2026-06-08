package com.codex.pearlshop.persistence.mapper;

import com.codex.pearlshop.persistence.entity.SupportConversationEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface SupportConversationMapper {

    @Select("""
            SELECT c.id, c.user_id, c.status, c.last_message, c.last_message_at,
                   c.unread_user_count, c.unread_admin_count, c.created_at, c.updated_at,
                   u.nickname AS user_nickname, u.phone AS user_phone
            FROM cs_conversation c
            JOIN ums_user u ON u.id = c.user_id
            WHERE c.user_id = #{userId}
              AND c.status = 'OPEN'
            ORDER BY c.id DESC
            LIMIT 1
            """)
    SupportConversationEntity findOpenByUserId(Long userId);

    @Select("""
            SELECT c.id, c.user_id, c.status, c.last_message, c.last_message_at,
                   c.unread_user_count, c.unread_admin_count, c.created_at, c.updated_at,
                   u.nickname AS user_nickname, u.phone AS user_phone
            FROM cs_conversation c
            JOIN ums_user u ON u.id = c.user_id
            WHERE c.id = #{id}
            LIMIT 1
            """)
    SupportConversationEntity findById(Long id);

    @Select("""
            SELECT c.id, c.user_id, c.status, c.last_message, c.last_message_at,
                   c.unread_user_count, c.unread_admin_count, c.created_at, c.updated_at,
                   u.nickname AS user_nickname, u.phone AS user_phone
            FROM cs_conversation c
            JOIN ums_user u ON u.id = c.user_id
            WHERE (#{status} IS NULL OR c.status = #{status})
              AND (#{keyword} IS NULL OR u.nickname LIKE CONCAT('%', #{keyword}, '%')
                   OR u.phone LIKE CONCAT('%', #{keyword}, '%'))
            ORDER BY (c.unread_admin_count > 0) DESC, c.last_message_at DESC, c.id DESC
            """)
    List<SupportConversationEntity> findAdminList(@Param("status") String status,
                                                  @Param("keyword") String keyword);

    @Insert("""
            INSERT INTO cs_conversation (
                user_id, status, last_message, last_message_at,
                unread_user_count, unread_admin_count, created_at, updated_at
            )
            VALUES (
                #{userId}, #{status}, #{lastMessage}, #{lastMessageAt},
                #{unreadUserCount}, #{unreadAdminCount}, #{createdAt}, #{updatedAt}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SupportConversationEntity entity);

    @Update("""
            UPDATE cs_conversation
            SET status = 'OPEN',
                last_message = #{content},
                last_message_at = NOW(),
                unread_admin_count = unread_admin_count + 1,
                updated_at = NOW()
            WHERE id = #{conversationId}
            """)
    int touchAfterUserMessage(@Param("conversationId") Long conversationId,
                              @Param("content") String content);

    @Update("""
            UPDATE cs_conversation
            SET last_message = #{content},
                last_message_at = NOW(),
                unread_user_count = unread_user_count + 1,
                updated_at = NOW()
            WHERE id = #{conversationId}
            """)
    int touchAfterAgentMessage(@Param("conversationId") Long conversationId,
                               @Param("content") String content);

    @Update("""
            UPDATE cs_conversation
            SET unread_user_count = 0,
                updated_at = NOW()
            WHERE id = #{conversationId}
            """)
    int clearUserUnread(Long conversationId);

    @Update("""
            UPDATE cs_conversation
            SET unread_admin_count = 0,
                updated_at = NOW()
            WHERE id = #{conversationId}
            """)
    int clearAdminUnread(Long conversationId);

    @Update("""
            UPDATE cs_conversation
            SET status = #{status},
                updated_at = NOW()
            WHERE id = #{conversationId}
            """)
    int updateStatus(@Param("conversationId") Long conversationId,
                     @Param("status") String status);
}
