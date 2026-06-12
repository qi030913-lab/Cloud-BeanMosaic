package com.codex.pearlshop.persistence.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface DashboardMetricsMapper {

    @Select("""
            SELECT COALESCE(SUM(pay_amount), 0)
            FROM oms_order
            WHERE pay_status = 1
              AND pay_time IS NOT NULL
              AND pay_time >= #{start}
              AND pay_time < #{end}
            """)
    BigDecimal sumPaidAmountBetween(@Param("start") LocalDateTime start,
                                    @Param("end") LocalDateTime end);

    @Select("""
            SELECT COUNT(1)
            FROM oms_order
            WHERE created_at >= #{start}
              AND created_at < #{end}
            """)
    long countOrdersCreatedBetween(@Param("start") LocalDateTime start,
                                   @Param("end") LocalDateTime end);

    @Select("""
            SELECT COUNT(1)
            FROM oms_order
            """)
    long countAllOrders();

    @Select("""
            SELECT COUNT(1)
            FROM oms_order
            WHERE order_status = #{orderStatus}
            """)
    long countOrdersByStatus(@Param("orderStatus") Integer orderStatus);

    @Select("""
            SELECT COUNT(1)
            FROM pms_product
            WHERE on_sale = 1
              AND stock <= 20
            """)
    long countLowStockProducts();

    @Select("""
            SELECT COUNT(1)
            FROM ums_user
            WHERE created_at >= #{start}
              AND created_at < #{end}
            """)
    long countUsersCreatedBetween(@Param("start") LocalDateTime start,
                                  @Param("end") LocalDateTime end);

    @Select("""
            SELECT COUNT(1)
            FROM cs_conversation
            WHERE status = 'OPEN'
              AND unread_admin_count > 0
            """)
    long countOpenUnreadAdminConversations();

    @Select("""
            SELECT DATE_FORMAT(created_at, '%Y-%m-%d') AS day, COUNT(1) AS value
            FROM oms_order
            WHERE created_at >= #{start}
              AND created_at < #{end}
            GROUP BY DATE(created_at)
            ORDER BY day ASC
            """)
    List<DailyCountMetric> countOrdersTrend(@Param("start") LocalDateTime start,
                                            @Param("end") LocalDateTime end);

    @Select("""
            SELECT DATE_FORMAT(pay_time, '%Y-%m-%d') AS day, COUNT(1) AS value
            FROM oms_order
            WHERE pay_status = 1
              AND pay_time IS NOT NULL
              AND pay_time >= #{start}
              AND pay_time < #{end}
            GROUP BY DATE(pay_time)
            ORDER BY day ASC
            """)
    List<DailyCountMetric> countPaidOrdersTrend(@Param("start") LocalDateTime start,
                                                @Param("end") LocalDateTime end);

    @Select("""
            SELECT DATE_FORMAT(pay_time, '%Y-%m-%d') AS day, COALESCE(SUM(pay_amount), 0) AS value
            FROM oms_order
            WHERE pay_status = 1
              AND pay_time IS NOT NULL
              AND pay_time >= #{start}
              AND pay_time < #{end}
            GROUP BY DATE(pay_time)
            ORDER BY day ASC
            """)
    List<DailyAmountMetric> sumPaidAmountTrend(@Param("start") LocalDateTime start,
                                               @Param("end") LocalDateTime end);

    @Select("""
            SELECT source_type AS name, COUNT(1) AS value
            FROM oms_order
            WHERE source_type IS NOT NULL
              AND source_type <> ''
            GROUP BY source_type
            ORDER BY value DESC, source_type ASC
            """)
    List<NamedMetric> countOrderSources();

    @Select("""
            SELECT name, stock AS value
            FROM pms_product
            WHERE on_sale = 1
              AND stock <= 20
            ORDER BY stock ASC, sales DESC, id ASC
            LIMIT #{limit}
            """)
    List<NamedMetric> findInventoryWarnings(@Param("limit") int limit);

    @Select("""
            SELECT COALESCE(c.name, p.category_code) AS name, COALESCE(SUM(oi.quantity), 0) AS value
            FROM oms_order_item oi
            JOIN oms_order o ON o.order_no = oi.order_no
            JOIN pms_product p ON p.product_code = oi.product_code
            LEFT JOIN pms_category c ON c.category_code = p.category_code
            WHERE o.pay_status = 1
            GROUP BY p.category_code, c.name
            ORDER BY value DESC, name ASC
            LIMIT 5
            """)
    List<NamedMetric> rankPaidOrderCategories();

    @Select("""
            SELECT COUNT(1)
            FROM oms_order
            WHERE pay_status = 1
            """)
    long countPaidOrders();

    @Select("""
            SELECT COUNT(1)
            FROM oms_order
            WHERE order_status IN (2, 3)
            """)
    long countDeliveredOrders();

    @Select("""
            SELECT COUNT(1)
            FROM oms_order
            WHERE order_status = 3
            """)
    long countCompletedOrders();

    @Select("""
            SELECT COUNT(1)
            FROM oms_order
            WHERE order_status = 0
              AND pay_status = 0
              AND created_at < #{cutoff}
            """)
    long countOverduePendingPayOrders(@Param("cutoff") LocalDateTime cutoff);

    class DailyCountMetric {
        private String day;
        private Long value;

        public String getDay() {
            return day;
        }

        public void setDay(String day) {
            this.day = day;
        }

        public Long getValue() {
            return value;
        }

        public void setValue(Long value) {
            this.value = value;
        }
    }

    class DailyAmountMetric {
        private String day;
        private BigDecimal value;

        public String getDay() {
            return day;
        }

        public void setDay(String day) {
            this.day = day;
        }

        public BigDecimal getValue() {
            return value;
        }

        public void setValue(BigDecimal value) {
            this.value = value;
        }
    }

    class NamedMetric {
        private String name;
        private Long value;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Long getValue() {
            return value;
        }

        public void setValue(Long value) {
            this.value = value;
        }
    }
}
