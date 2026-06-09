package com.codex.pearlshop.persistence.mapper;

import com.codex.pearlshop.persistence.entity.UserEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface UserMapper {

    @Select("""
            SELECT id, openid, unionid, nickname, phone, city, order_count, level
            FROM ums_user
            WHERE id = #{id}
            LIMIT 1
            """)
    UserEntity findById(Long id);

    @Select("""
            SELECT id, openid, unionid, nickname, phone, city, order_count, level
            FROM ums_user
            WHERE openid = #{openid}
            LIMIT 1
            """)
    UserEntity findByOpenId(@Param("openid") String openid);

    @Select("""
            SELECT COUNT(1)
            FROM ums_user
            WHERE (#{keyword} IS NULL OR nickname LIKE CONCAT('%', #{keyword}, '%')
                OR phone LIKE CONCAT('%', #{keyword}, '%')
                OR city LIKE CONCAT('%', #{keyword}, '%'))
            """)
    long countAll(@Param("keyword") String keyword);

    @Select("""
            SELECT id, openid, unionid, nickname, phone, city, order_count, level
            FROM ums_user
            WHERE (#{keyword} IS NULL OR nickname LIKE CONCAT('%', #{keyword}, '%')
                OR phone LIKE CONCAT('%', #{keyword}, '%')
                OR city LIKE CONCAT('%', #{keyword}, '%'))
            ORDER BY id ASC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<UserEntity> findPage(@Param("keyword") String keyword,
                              @Param("offset") int offset,
                              @Param("limit") int limit);

    @Insert("""
            INSERT INTO ums_user (openid, unionid, nickname, phone, city, order_count, level)
            VALUES (#{openid}, #{unionId}, #{nickname}, #{phone}, #{city}, #{orderCount}, #{level})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserEntity entity);

    @Update("""
            UPDATE ums_user
            SET unionid = #{unionId},
                nickname = #{nickname},
                updated_at = NOW()
            WHERE id = #{id}
            """)
    int updateLoginProfile(UserEntity entity);

    @Update("""
            UPDATE ums_user
            SET order_count = order_count + 1
            WHERE id = #{userId}
            """)
    int increaseOrderCount(@Param("userId") Long userId);
}
