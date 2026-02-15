package com.neuro.repository;

import com.neuro.dto.request.ProductReportRequest;
import com.neuro.entity.OrderDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderDetailsRepository extends JpaRepository<OrderDetails, String> {

    // Top sản phẩm bán chạy
    @Query("""
                SELECT p.productId,
                       p.productName,
                       SUM(od.quantity),
                       SUM(od.quantity * p.price),
                       COALESCE(img.imageUrl, ''),
                       p.category.categoryName,
                       p.brand.brandName
                FROM OrderDetails od
                JOIN od.product p
                LEFT JOIN p.productImages img ON img.isThumbnail = true
                GROUP BY p.productId, p.productName, img.imageUrl, p.category.categoryName, p.brand.brandName
                ORDER BY SUM(od.quantity) DESC
            """)
    List<Object[]> getTopSellingProducts();

    @Query("""
                SELECT
                   MONTH(o.createdAt) AS month,
                    SUM(od.quantity * od.price) AS totalRevenue,
                    SUM(od.quantity) AS totalSold
                FROM OrderDetails od
                JOIN od.order o
                WHERE YEAR(o.createdAt) = YEAR(CURRENT_DATE)
                GROUP BY MONTH(o.createdAt)
                ORDER BY MONTH(o.createdAt)
            """)
    List<Object[]> getMonthlyRevenueAndSales();

    // Top danh mục có doanh thu cao
    @Query("""
                SELECT od.product.category.categoryName, SUM(od.quantity * od.price)
                FROM OrderDetails od
                GROUP BY od.product.category.categoryName
                ORDER BY SUM(od.quantity * od.price) DESC
            """)
    List<Object[]> getTopRevenueCategories();

    // Theo ngày
    @Query(
            """
                    SELECT p.productName,
                           SUM(od.quantity * od.price),
                           SUM(od.quantity),
                           DATE(o.createdAt)
                    FROM OrderDetails od
                    JOIN od.product p
                    JOIN od.order o
                    GROUP BY p.productName, DATE(o.createdAt)
                    ORDER BY DATE(o.createdAt)
                    """
    )
    List<Object[]> getRevenueByProductPerDay();

    // Theo tháng
    @Query(
            """
                    SELECT p.productName,
                           SUM(od.quantity * od.price),
                           SUM(od.quantity),
                           MONTH(o.createdAt),
                           YEAR(o.createdAt)
                    FROM OrderDetails od
                    JOIN od.product p
                    JOIN od.order o
                    GROUP BY p.productName, YEAR(o.createdAt), MONTH(o.createdAt)
                    ORDER BY YEAR(o.createdAt), MONTH(o.createdAt)
                    """
    )
    List<Object[]> getRevenueByProductPerMonth();

    // Theo năm
    @Query(
            """
                    SELECT p.productName,
                           SUM(od.quantity * od.price),
                           SUM(od.quantity),
                           YEAR(o.createdAt)
                    FROM OrderDetails od
                    JOIN od.product p
                    JOIN od.order o
                    GROUP BY p.productName, YEAR(o.createdAt)
                    ORDER BY YEAR(o.createdAt)
                    """
    )
    List<Object[]> getRevenueByProductPerYear();

    @Query("SELECT new com.neuro.dto.request.ProductReportRequest(" +
            "p.productId, p.productName, SUM(1), SUM(p.price)) " +
            "FROM OrderDetails od " +
            "JOIN od.order o " +
            "JOIN od.product p " +
            "WHERE o.createdAt BETWEEN :start AND :end " +
            "GROUP BY p.productId, p.productName")
    List<ProductReportRequest> getProductReport(@Param("start") LocalDateTime start,
                                                @Param("end") LocalDateTime end);


    @Query("""
                SELECT DATE(o.createdAt), SUM(o.totalAmount)
                FROM Order o
                WHERE o.createdAt BETWEEN :start AND :end
                GROUP BY DATE(o.createdAt)
                ORDER BY DATE(o.createdAt)
            """)
    List<Object[]> getRevenueByDateRange(@Param("start") LocalDateTime start,
                                         @Param("end") LocalDateTime end);

    // Tổng doanh thu
    @Query("""
                SELECT SUM(od.price * od.quantity)
                FROM OrderDetails od
            """)
    Double getTotalRevenue();
}

