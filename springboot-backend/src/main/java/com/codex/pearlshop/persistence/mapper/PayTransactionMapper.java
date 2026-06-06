package com.codex.pearlshop.persistence.mapper;

import com.codex.pearlshop.persistence.entity.PayTransactionEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface PayTransactionMapper {

    @Select("""
            SELECT id, order_no, prepay_id, transaction_no, pay_amount, pay_status
            FROM pay_transaction
            WHERE order_no = #{orderNo}
            LIMIT 1
            """)
    PayTransactionEntity findByOrderNo(String orderNo);

    @Insert("""
            INSERT INTO pay_transaction (order_no, prepay_id, transaction_no, pay_amount, pay_status)
            VALUES (#{orderNo}, #{prepayId}, #{transactionNo}, #{payAmount}, #{payStatus})
            """)
    int insert(PayTransactionEntity entity);

    @Update("""
            UPDATE pay_transaction
            SET prepay_id = #{prepayId},
                transaction_no = #{transactionNo},
                pay_amount = #{payAmount},
                pay_status = #{payStatus},
                updated_at = NOW()
            WHERE order_no = #{orderNo}
            """)
    int update(PayTransactionEntity entity);
}
