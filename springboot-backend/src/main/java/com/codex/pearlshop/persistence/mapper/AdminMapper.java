package com.codex.pearlshop.persistence.mapper;

import com.codex.pearlshop.persistence.entity.AdminEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface AdminMapper {

    @Select("""
            SELECT id, username, password, display_name, role_code, status
            FROM sys_admin
            WHERE username = #{username}
            LIMIT 1
            """)
    AdminEntity findByUsername(String username);

    @Update("""
            UPDATE sys_admin
            SET password = #{password},
                updated_at = NOW()
            WHERE id = #{adminId}
            """)
    int updatePassword(@Param("adminId") Long adminId, @Param("password") String password);
}
