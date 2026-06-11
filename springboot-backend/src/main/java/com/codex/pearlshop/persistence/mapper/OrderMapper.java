package com.codex.pearlshop.persistence.mapper;

import com.codex.pearlshop.persistence.entity.OrderEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface OrderMapper {

    @Select("""
            SELECT COUNT(1)
            FROM oms_order
            WHERE (#{keyword} IS NULL OR order_no LIKE CONCAT('%', #{keyword}, '%')
                OR receiver_phone LIKE CONCAT('%', #{keyword}, '%')
                OR receiver_name LIKE CONCAT('%', #{keyword}, '%'))
              AND (#{payStatus} IS NULL OR pay_status = #{payStatus})
              AND (#{orderStatus} IS NULL OR order_status = #{orderStatus})
            """)
    long countAdminList(@Param("keyword") String keyword,
                        @Param("payStatus") Integer payStatus,
                        @Param("orderStatus") Integer orderStatus);

    @Select("""
            SELECT id, order_no, user_id, total_amount, pay_amount, order_status, pay_status, source_type,
                   receiver_name, receiver_phone, receiver_address, remark, logistics_company, logistics_no,
                   pay_time, deliver_time, created_at
            FROM oms_order
            WHERE order_no = #{orderNo}
            LIMIT 1
            """)
    OrderEntity findByOrderNo(String orderNo);

    @Select("""
            SELECT id, order_no, user_id, total_amount, pay_amount, order_status, pay_status, source_type,
                   receiver_name, receiver_phone, receiver_address, remark, logistics_company, logistics_no,
                   pay_time, deliver_time, created_at
            FROM oms_order
            WHERE user_id = #{userId}
              AND (#{status} IS NULL OR order_status = #{status})
            ORDER BY created_at DESC
            """)
    List<OrderEntity> findMiniList(@Param("userId") Long userId, @Param("status") Integer status);

    @Select("""
            SELECT id, order_no, user_id, total_amount, pay_amount, order_status, pay_status, source_type,
                   receiver_name, receiver_phone, receiver_address, remark, logistics_company, logistics_no,
                   pay_time, deliver_time, created_at
            FROM oms_order
            WHERE (#{keyword} IS NULL OR order_no LIKE CONCAT('%', #{keyword}, '%')
                OR receiver_phone LIKE CONCAT('%', #{keyword}, '%')
                OR receiver_name LIKE CONCAT('%', #{keyword}, '%'))
              AND (#{payStatus} IS NULL OR pay_status = #{payStatus})
              AND (#{orderStatus} IS NULL OR order_status = #{orderStatus})
            ORDER BY created_at DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<OrderEntity> findAdminList(@Param("keyword") String keyword,
                                    @Param("payStatus") Integer payStatus,
                                    @Param("orderStatus") Integer orderStatus,
                                    @Param("offset") int offset,
                                    @Param("limit") int limit);

    @Insert("""
            INSERT INTO oms_order (order_no, user_id, total_amount, pay_amount, order_status, pay_status, source_type,
                                   receiver_name, receiver_phone, receiver_address, remark, created_at, updated_at)
            VALUES (#{orderNo}, #{userId}, #{totalAmount}, #{payAmount}, #{orderStatus}, #{payStatus}, #{sourceType},
                    #{receiverName}, #{receiverPhone}, #{receiverAddress}, #{remark}, #{createdAt}, NOW())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OrderEntity entity);

    @Update("""
            UPDATE oms_order
            SET order_status = #{orderStatus},
                pay_status = #{payStatus},
                pay_time = #{payTime},
                deliver_time = #{deliverTime},
                logistics_company = #{logisticsCompany},
                logistics_no = #{logisticsNo},
                updated_at = NOW()
            WHERE order_no = #{orderNo}
            """)
    int updateStatus(OrderEntity entity);

    @Update("""
            UPDATE oms_order
            SET order_status = #{targetOrderStatus},
                pay_status = #{targetPayStatus},
                pay_time = #{payTime},
                updated_at = NOW()
            WHERE order_no = #{orderNo}
              AND order_status = #{sourceOrderStatus}
              AND pay_status = #{sourcePayStatus}
            """)
    int updatePaymentStatusIfMatch(@Param("orderNo") String orderNo,
                                   @Param("sourceOrderStatus") Integer sourceOrderStatus,
                                   @Param("sourcePayStatus") Integer sourcePayStatus,
                                   @Param("targetOrderStatus") Integer targetOrderStatus,
                                   @Param("targetPayStatus") Integer targetPayStatus,
                                   @Param("payTime") java.time.LocalDateTime payTime);

    @Update("""
            UPDATE oms_order
            SET order_status = #{targetOrderStatus},
                updated_at = NOW()
            WHERE order_no = #{orderNo}
              AND order_status = #{sourceOrderStatus}
              AND pay_status = #{payStatus}
            """)
    int updateOrderStatusIfMatch(@Param("orderNo") String orderNo,
                                 @Param("sourceOrderStatus") Integer sourceOrderStatus,
                                 @Param("payStatus") Integer payStatus,
                                 @Param("targetOrderStatus") Integer targetOrderStatus);
}
