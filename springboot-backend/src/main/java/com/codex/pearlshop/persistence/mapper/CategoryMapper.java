package com.codex.pearlshop.persistence.mapper;

import com.codex.pearlshop.persistence.entity.CategoryEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {

    @Select("""
            SELECT id, category_code, name, description, sort_order
            FROM pms_category
            ORDER BY sort_order ASC, id ASC
            """)
    List<CategoryEntity> findAll();

    @Select("""
            SELECT id, category_code, name, description, sort_order
            FROM pms_category
            WHERE category_code = #{categoryCode}
            LIMIT 1
            """)
    CategoryEntity findByCode(String categoryCode);
}
