package com.neuro.service;

import com.neuro.dto.response.statistic.*;
import com.neuro.enums.BlogCategoriesStatus;
import com.neuro.enums.UserStatus;
import com.neuro.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor

public class StatisticsService {
    private final UserRepository userRepository;
    private final BlogRepository blogRepository;
    private final BlogCategoriesRepository blogCategoriesRepository;
    private final FlashSaleRepository flashSaleRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderDetailsRepository orderDetailsRepository;

    public OverviewResponse getOverview() {
        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime now = LocalDateTime.now();

        long totalUsers = userRepository.count();
        long newUsers = userRepository.countNewUsers(startOfMonth, now);

        long totalOrders = orderRepository.countAllOrders();
        long newOrders = orderRepository.countNewOrders(startOfMonth, now);

        double totalRevenue = orderRepository.getTotalRevenue();

        long totalBlogs = blogRepository.count();
        long totalActiveCategories = blogCategoriesRepository.countByBlogCategoryStatus(BlogCategoriesStatus.ACTIVE);
        long totalFlashSales = flashSaleRepository.count();

        return OverviewResponse.builder()
                .totalUsers(totalUsers)
                .newUsers(newUsers)
                .totalOrders(totalOrders)
                .newOrders(newOrders)
                .totalRevenue(totalRevenue)
                .totalBlogs(totalBlogs)
                .totalActiveCategories(totalActiveCategories)
                .totalFlashSales(totalFlashSales)
                .build();
    }

    public List<BlogStatisticsResponse> getBlogByAuthor() {
        return blogRepository.countBlogsByAuthor()
                .stream()
                .map(obj -> BlogStatisticsResponse.builder()
                        .authorName((String) obj[0])
                        .totalBlogs((Long) obj[1])
                        .build())
                .toList();
    }

    // Thống kê flash sale
    public List<FlashSaleStatisticsResponse> getFlashSaleSummary() {
        return flashSaleRepository.getFlashSaleStatistics()
                .stream()
                .map(obj -> FlashSaleStatisticsResponse.builder()
                        .flashSaleName((String) obj[0])
                        .totalRevenue((Double) obj[1])
                        .totalSoldProducts((Long) obj[2])
                        .build())
                .toList();
    }

    // Thống kê người dùng
    public UserStatisticsResponse getUserStatistics() {
        long total = userRepository.count();
        long active = userRepository.countByUserStatus(UserStatus.ACTIVE);
        long inactive = total - active;
//        long newUsers = userRepository.countNewUsersThisMonth();

        return UserStatisticsResponse.builder()
                .totalUsers(total)
                .activeUsers(active)
                .inactiveUsers(inactive)
//                .newUsersThisMonth(newUsers)
                .build();
    }
//    public OrderOverviewResponse getOverview() {
//        long totalOrders = orderRepository.count();
//        long completedOrders = orderRepository.countByStatus("COMPLETED");
//        long canceledOrders = orderRepository.countByStatus("CANCELED");
//
//        double totalRevenue = orderRepository.findAll()
//                .stream()
//                .mapToDouble(o -> o.getTotalPrice() == null ? 0 : o.getTotalPrice())
//                .sum();
//
//        double avgOrderValue = totalOrders > 0 ? totalRevenue / totalOrders : 0;
//
//        return OrderOverviewResponse.builder()
//                .totalOrders(totalOrders)
//                .completedOrders(completedOrders)
//                .canceledOrders(canceledOrders)
//                .totalRevenue(totalRevenue)
//                .averageOrderValue(avgOrderValue)
//                .build();
//    }

    // 📅 Doanh thu theo ngày (theo khoảng thời gian)
    public List<RevenueByDateResponse> getRevenueByDateRange() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1).minusNanos(1);
        return orderRepository.getRevenueByDateRange(start, end)
                .stream()
                .map(obj -> RevenueByDateResponse.builder()
                        .date((LocalDate) obj[0])
                        .revenue((Double) obj[1])
                        .orderCount((Long) obj[2])
                        .build())
                .toList();
    }

    // 🏆 Top sản phẩm bán chạy
    public List<TopProductResponse> getTopProducts() {
        return orderDetailsRepository.getTopSellingProducts()
                .stream()
                .map(obj -> TopProductResponse.builder()
                        .productId((String) obj[0])
                        .productName((String) obj[1])
                        .totalSold(((Number) obj[2]).longValue())
                        .totalRevenue(((Number) obj[3]).doubleValue())
                        .linkImg((String) obj[4])
                        .categoryName((String) obj[5])
                        .build())
                .limit(10)
                .toList();
    }


    // 🏷 Top danh mục doanh thu cao
    public List<TopCategoryResponse> getTopCategories() {
        return orderDetailsRepository.getTopRevenueCategories()
                .stream()
                .map(obj -> TopCategoryResponse.builder()
                        .categoryName((String) obj[0])
                        .totalRevenue((Double) obj[1])
                        .build())
                .limit(10)
                .toList();
    }

    public List<MonthlyResponse> getRevenueAndSalesByMonth() {
        return orderDetailsRepository.getMonthlyRevenueAndSales()
                .stream()
                .map(obj -> MonthlyResponse.builder()
                        .month(((Number) obj[0]).intValue())
                        .totalRevenue(((Number) obj[1]).doubleValue())
                        .totalSold(((Number) obj[2]).longValue())
                        .build())
                .toList();
    }
}
