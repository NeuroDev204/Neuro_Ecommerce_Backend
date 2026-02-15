package com.neuro.controller;


import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.statistic.*;
import com.neuro.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    // 📊 Tổng quan hệ thống
    @GetMapping("/overview")
    public ApiResponse<OverviewResponse> getOverview() {
        return ApiResponse.<OverviewResponse>builder()
                .result(statisticsService.getOverview())
                .build();
    }

    // 📘 Thống kê blog theo tác giả
    @GetMapping("/blogs/author")
    public ApiResponse<List<BlogStatisticsResponse>> getBlogByAuthor() {
        return ApiResponse.<List<BlogStatisticsResponse>>builder()
                .result(statisticsService.getBlogByAuthor())
                .build();
    }

    // 💰 Thống kê Flash Sale
    @GetMapping("/flash-sales")
    public ApiResponse<List<FlashSaleStatisticsResponse>> getFlashSaleSummary() {
        return ApiResponse.<List<FlashSaleStatisticsResponse>>builder()
                .result(statisticsService.getFlashSaleSummary())
                .build();
    }

    // 👥 Thống kê người dùng
    @GetMapping("/users")
    public ApiResponse<UserStatisticsResponse> getUserStatistics() {
        return ApiResponse.<UserStatisticsResponse>builder()
                .result(statisticsService.getUserStatistics())
                .build();
    }
    // Doanh thu theo ngày
    @GetMapping("/daily")
    public ApiResponse<List<RevenueByDateResponse>> getRevenueByDate(
            ) {
        return ApiResponse.<List<RevenueByDateResponse>>builder()
                .result(statisticsService.getRevenueByDateRange())
                .build();
    }
    // Top sản phẩm
    @GetMapping("/top-products")
    public ApiResponse<List<TopProductResponse>> getTopProducts() {
        return ApiResponse.<List<TopProductResponse>>builder()
                .result(statisticsService.getTopProducts())
                .build();
    }
    // Top danh mục
    @GetMapping("/top-categories")
    public ApiResponse<List<TopCategoryResponse>> getTopCategories() {
        return ApiResponse.<List<TopCategoryResponse>>builder()
                .result(statisticsService.getTopCategories())
                .build();
    }

    @GetMapping("/revenue/monthly")
    public ApiResponse<List<MonthlyResponse>> getMonthlyRevenueAndSales() {
        return ApiResponse.<List<MonthlyResponse>>builder()
                .result(statisticsService.getRevenueAndSalesByMonth())
                .build();
    }
}
