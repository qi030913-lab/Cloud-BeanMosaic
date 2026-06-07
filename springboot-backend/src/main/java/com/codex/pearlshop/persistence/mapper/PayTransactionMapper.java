package com.codex.pearlshop.persistence.mapper;

import com.codex.pearlshop.persistence.entity.PayTransactionEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface PayTransactionMapper {

    @Select("""
            SELECT id, order_no, openid, prepay_id, transaction_no, pay_amount, pay_status,
                   trade_state, success_time, notify_time, notify_raw
            FROM pay_transaction
            WHERE order_no = #{orderNo}
            LIMIT 1
            """)
    PayTransactionEntity findByOrderNo(String orderNo);

    @Insert("""
            INSERT INTO pay_transaction (order_no, openid, prepay_id, transaction_no, pay_amount, pay_status,
                                         trade_state, success_time, notify_time, notify_raw)
            VALUES (#{orderNo}, #{openid}, #{prepayId}, #{transactionNo}, #{payAmount}, #{payStatus},
                    #{tradeState}, #{successTime}, #{notifyTime}, #{notifyRaw})
            """)
    int insert(PayTransactionEntity entity);

    @Update("""
            UPDATE pay_transaction
            SET openid = #{openid},
                prepay_id = #{prepayId},
                transaction_no = #{transactionNo},
                pay_amount = #{payAmount},
                pay_status = #{payStatus},
                trade_state = #{tradeState},
                success_time = #{successTime},
                notify_time = #{notifyTime},
                notify_raw = #{notifyRaw},
                updated_at = NOW()
            WHERE order_no = #{orderNo}
            """)
    int update(PayTransactionEntity entity);
}
