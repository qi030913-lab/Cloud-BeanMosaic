package com.codex.pearlshop.persistence.mapper;

import com.codex.pearlshop.persistence.entity.OrderItemEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderItemMapper {

    @Select("""
            SELECT id, order_id, order_no, product_code, product_name, product_tag, price, quantity
            FROM oms_order_item
            WHERE order_no = #{orderNo}
            ORDER BY id ASC
            """)
    List<OrderItemEntity> findByOrderNo(String orderNo);

    @Insert("""
            INSERT INTO oms_order_item (order_id, order_no, product_code, product_name, product_tag, price, quantity)
            VALUES (#{orderId}, #{orderNo}, #{productCode}, #{productName}, #{productTag}, #{price}, #{quantity})
            """)
    int insert(OrderItemEntity entity);
}
