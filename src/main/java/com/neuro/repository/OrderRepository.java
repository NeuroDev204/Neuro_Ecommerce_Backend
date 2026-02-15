package com.neuro.repository;

import com.neuro.entity.Order;
import com.neuro.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, String> {

    @Query("""
                SELECT MONTH(o.createdAt) AS month, COALESCE(SUM(o.totalAmount), 0)
                FROM Order o
                WHERE YEAR(o.createdAt) = :year
                  AND o.orderStatus = 'COMPLETED'
                GROUP BY MONTH(o.createdAt)
                ORDER BY MONTH(o.createdAt)
            """)
    List<Object[]> getMonthlyRevenue(@Param("year") int year);

    // Tổng hợp theo ngày
    @Query("SELECT DATE(o.createdAt), COUNT(o), SUM(o.totalAmount) " +
            "FROM Order o WHERE o.orderStatus = 'COMPLETED' " +
            "GROUP BY DATE(o.createdAt)")
    List<Object[]> countOrdersByDay();

    // Tổng hợp theo tháng
    @Query("SELECT FUNCTION('YEAR', o.createdAt), FUNCTION('MONTH', o.createdAt), COUNT(o), SUM(o.totalAmount) " +
            "FROM Order o WHERE o.orderStatus = 'COMPLETED' " +
            "GROUP BY FUNCTION('YEAR', o.createdAt), FUNCTION('MONTH', o.createdAt)")
    List<Object[]> countOrdersByMonth();

    // Tổng hợp theo năm
    @Query("SELECT FUNCTION('YEAR', o.createdAt), COUNT(o), SUM(o.totalAmount) " +
            "FROM Order o WHERE o.orderStatus = 'COMPLETED' " +
            "GROUP BY FUNCTION('YEAR', o.createdAt)")
    List<Object[]> countOrdersByYear();

    // Lấy chi tiết đơn theo khoảng thời gian
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :start AND :end AND o.orderStatus = 'COMPLETED'")
    List<Order> findCompletedOrdersBetween(@Param("start") LocalDateTime start,
                                           @Param("end") LocalDateTime end);

    long countByOrderStatus(OrderStatus status);

    @Query("""
                SELECT DATE(o.createdAt), SUM(o.totalAmount)
                FROM Order o
                WHERE o.createdAt BETWEEN :start AND :end
                GROUP BY DATE(o.createdAt)
                ORDER BY DATE(o.createdAt)
            """)
    List<Object[]> getRevenueByDateRange(@Param("start") LocalDateTime start,
                                         @Param("end") LocalDateTime end);

    @Query("""
                SELECT COUNT(o) FROM Order o
            """)
    long countAllOrders();

    @Query("""
                SELECT COUNT(o) FROM Order o
                WHERE o.createdAt BETWEEN :start AND :end
            """)
    long countNewOrders(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("""
                SELECT COALESCE(SUM(o.totalAmount), 0)
                FROM Order o
                WHERE o.orderStatus = 'COMPLETED'
            """)
    double getTotalRevenue();


    @EntityGraph(attributePaths = {"orderDetails", "orderDetails.product"})
    Page<Order> findByUser_UserId(String userId, Pageable pageable);

    @EntityGraph(attributePaths = {"orderDetails", "orderDetails.product", "payment", "shippingAddress"})
    Optional<Order> findWithDetailsByOrderId(String orderId);

}
