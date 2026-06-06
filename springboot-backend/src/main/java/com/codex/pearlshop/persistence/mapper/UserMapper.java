package com.codex.pearlshop.persistence.mapper;

import com.codex.pearlshop.persistence.entity.UserEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface UserMapper {

    @Select("""
            SELECT id, nickname, phone, city, order_count, level
            FROM ums_user
            WHERE id = #{id}
            LIMIT 1
            """)
    UserEntity findById(Long id);

    @Select("""
            SELECT id, nickname, phone, city, order_count, level
            FROM ums_user
            WHERE (#{keyword} IS NULL OR nickname LIKE CONCAT('%', #{keyword}, '%')
                OR phone LIKE CONCAT('%', #{keyword}, '%')
                OR city LIKE CONCAT('%', #{keyword}, '%'))
            ORDER BY id ASC
            """)
    List<UserEntity> findAll(@Param("keyword") String keyword);

    @Update("""
            UPDATE ums_user
            SET order_count = order_count + 1
            WHERE id = #{userId}
            """)
    int increaseOrderCount(@Param("userId") Long userId);
}
