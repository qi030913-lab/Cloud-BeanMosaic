package com.codex.pearlshop.persistence.mapper;

import com.codex.pearlshop.persistence.entity.ProductEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ProductMapper {

    @Select("""
            SELECT COUNT(1)
            FROM pms_product p
            WHERE (#{keyword} IS NULL OR p.name LIKE CONCAT('%', #{keyword}, '%') OR p.description LIKE CONCAT('%', #{keyword}, '%'))
              AND (#{categoryCode} IS NULL OR p.category_code = #{categoryCode})
              AND (#{statusText} IS NULL
                   OR (#{statusText} = '上架中' AND p.on_sale = 1 AND p.stock > 20)
                   OR (#{statusText} = '库存预警' AND p.on_sale = 1 AND p.stock <= 20)
                   OR (#{statusText} = '已下架' AND p.on_sale = 0))
            """)
    long countAdminList(@Param("keyword") String keyword,
                        @Param("categoryCode") String categoryCode,
                        @Param("statusText") String statusText);

    @Select("""
            SELECT
              p.id,
              p.product_code,
              p.category_code,
              c.name AS category_name,
              p.name,
              p.description,
              p.detail_image_url,
              p.detail_content,
              p.price,
              p.stock,
              p.sales,
              p.tag,
              p.on_sale
            FROM pms_product p
            LEFT JOIN pms_category c ON c.category_code = p.category_code
            WHERE p.on_sale = 1
              AND (#{categoryCode} IS NULL OR p.category_code = #{categoryCode})
              AND (#{keyword} IS NULL OR p.name LIKE CONCAT('%', #{keyword}, '%') OR p.description LIKE CONCAT('%', #{keyword}, '%'))
            ORDER BY p.id ASC
            """)
    List<ProductEntity> findMiniList(@Param("categoryCode") String categoryCode, @Param("keyword") String keyword);

    @Select("""
            SELECT
              p.id,
              p.product_code,
              p.category_code,
              c.name AS category_name,
              p.name,
              p.description,
              p.detail_image_url,
              p.detail_content,
              p.price,
              p.stock,
              p.sales,
              p.tag,
              p.on_sale
            FROM pms_product p
            LEFT JOIN pms_category c ON c.category_code = p.category_code
            WHERE (#{keyword} IS NULL OR p.name LIKE CONCAT('%', #{keyword}, '%') OR p.description LIKE CONCAT('%', #{keyword}, '%'))
              AND (#{categoryCode} IS NULL OR p.category_code = #{categoryCode})
              AND (#{statusText} IS NULL
                   OR (#{statusText} = '上架中' AND p.on_sale = 1 AND p.stock > 20)
                   OR (#{statusText} = '库存预警' AND p.on_sale = 1 AND p.stock <= 20)
                   OR (#{statusText} = '已下架' AND p.on_sale = 0))
            ORDER BY p.id ASC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<ProductEntity> findAdminList(@Param("keyword") String keyword,
                                      @Param("categoryCode") String categoryCode,
                                      @Param("statusText") String statusText,
                                      @Param("offset") int offset,
                                      @Param("limit") int limit);

    @Select("""
            SELECT
              p.id,
              p.product_code,
              p.category_code,
              c.name AS category_name,
              p.name,
              p.description,
              p.detail_image_url,
              p.detail_content,
              p.price,
              p.stock,
              p.sales,
              p.tag,
              p.on_sale
            FROM pms_product p
            LEFT JOIN pms_category c ON c.category_code = p.category_code
            WHERE p.product_code = #{productCode}
            LIMIT 1
            """)
    ProductEntity findByCode(String productCode);

    @Insert("""
            INSERT INTO pms_product (product_code, category_code, name, description, detail_image_url, detail_content, price, stock, sales, tag, on_sale)
            VALUES (#{productCode}, #{categoryCode}, #{name}, #{description}, #{detailImageUrl}, #{detailContent}, #{price}, #{stock}, #{sales}, #{tag}, #{onSale})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ProductEntity entity);

    @Update("""
            UPDATE pms_product
            SET category_code = #{categoryCode},
                name = #{name},
                description = #{description},
                detail_image_url = #{detailImageUrl},
                detail_content = #{detailContent},
                price = #{price},
                stock = #{stock},
                sales = #{sales},
                tag = #{tag},
                on_sale = #{onSale}
            WHERE product_code = #{productCode}
            """)
    int update(ProductEntity entity);

    @Update("""
            UPDATE pms_product
            SET on_sale = #{onSale}
            WHERE product_code = #{productCode}
            """)
    int updateOnSale(@Param("productCode") String productCode, @Param("onSale") Boolean onSale);

    @Update("""
            UPDATE pms_product
            SET stock = #{stock}
            WHERE product_code = #{productCode}
            """)
    int updateStock(@Param("productCode") String productCode, @Param("stock") Integer stock);

    @Update("""
            UPDATE pms_product
            SET stock = stock - #{quantity},
            WHERE product_code = #{productCode}
              AND stock >= #{quantity}
            """)
    int decreaseStock(@Param("productCode") String productCode, @Param("quantity") Integer quantity);

    @Update("""
            UPDATE pms_product
            SET stock = stock + #{quantity}
            WHERE product_code = #{productCode}
            """)
    int increaseStock(@Param("productCode") String productCode, @Param("quantity") Integer quantity);

    @Update("""
            UPDATE pms_product
            SET sales = sales + #{quantity}
            WHERE product_code = #{productCode}
            """)
    int increaseSales(@Param("productCode") String productCode, @Param("quantity") Integer quantity);
}
