package com.codex.pearlshop.persistence.mapper;

import com.codex.pearlshop.persistence.entity.CartItemEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CartMapper {

    @Select("""
            SELECT
              c.id,
              c.user_id,
              c.product_code,
              p.category_code,
              cat.name AS category_name,
              p.name,
              p.description,
              p.price,
              p.stock,
              p.sales,
              p.tag,
              c.quantity
            FROM oms_cart c
            JOIN pms_product p ON p.product_code = c.product_code
            LEFT JOIN pms_category cat ON cat.category_code = p.category_code
            WHERE c.user_id = #{userId}
            ORDER BY c.id ASC
            """)
    List<CartItemEntity> findByUserId(Long userId);

    @Select("""
            SELECT
              c.id,
              c.user_id,
              c.product_code,
              p.category_code,
              cat.name AS category_name,
              p.name,
              p.description,
              p.price,
              p.stock,
              p.sales,
              p.tag,
              c.quantity
            FROM oms_cart c
            JOIN pms_product p ON p.product_code = c.product_code
            LEFT JOIN pms_category cat ON cat.category_code = p.category_code
            WHERE c.user_id = #{userId}
              AND c.product_code = #{productCode}
            LIMIT 1
            """)
    CartItemEntity findByUserIdAndProductCode(@Param("userId") Long userId, @Param("productCode") String productCode);

    @Insert("""
            INSERT INTO oms_cart (user_id, product_code, quantity)
            VALUES (#{userId}, #{productCode}, #{quantity})
            """)
    int insert(@Param("userId") Long userId, @Param("productCode") String productCode, @Param("quantity") Integer quantity);

    @Update("""
            UPDATE oms_cart
            SET quantity = #{quantity}
            WHERE user_id = #{userId}
              AND product_code = #{productCode}
            """)
    int updateQuantity(@Param("userId") Long userId, @Param("productCode") String productCode, @Param("quantity") Integer quantity);

    @Delete("""
            DELETE FROM oms_cart
            WHERE user_id = #{userId}
              AND product_code = #{productCode}
            """)
    int deleteByUserIdAndProductCode(@Param("userId") Long userId, @Param("productCode") String productCode);

    @Delete("""
            DELETE FROM oms_cart
            WHERE user_id = #{userId}
            """)
    int deleteByUserId(@Param("userId") Long userId);
}
