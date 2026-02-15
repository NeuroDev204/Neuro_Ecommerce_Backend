package com.neuro.controller;

import com.neuro.dto.request.order.OrderChangeStatusRequest;
import com.neuro.dto.request.order.OrderClientRequest;
import com.neuro.dto.request.order.OrderDetailsRequest;
import com.neuro.dto.request.order.OrderSummaryRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.OrderResponse;
import com.neuro.entity.Order;
import com.neuro.service.OrderService;
import com.neuro.service.PdfReportService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderReportController {
    private final OrderService orderService;
    private final PdfReportService pdfReportService;

    // ✅ User xem danh sách order của chính mình (phân trang)
    @GetMapping("/me")
    public ResponseEntity<Page<OrderResponse>> getMyOrders(Pageable pageable) {
        return ResponseEntity.ok(orderService.getMyOrders(pageable));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderDetail(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.getOrderDetail(orderId));
    }

    // ✅ Admin xem tất cả order (phân trang)
    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getAllOrders(Pageable pageable) {
        return ResponseEntity.ok(orderService.getAllOrders(pageable));
    }


    // Tổng hợp theo tháng -> xuất PDF
    @GetMapping("/summary/month/pdf")
    public ResponseEntity<byte[]> getMonthlyReportPdf() throws Exception {
        List<OrderSummaryRequest> data = orderService.getReportByMonth();
        byte[] pdf = pdfReportService.exportOrderSummaryReport(data, "Báo cáo đơn hàng theo tháng");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("filename", "monthly_report.pdf");

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    @GetMapping("/detail/pdf")

    public ResponseEntity<byte[]> getDetailReportPdf(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end
    ) throws Exception {
        List<OrderDetailsRequest> data = orderService.getDetailReport(start, end);
        byte[] pdf = pdfReportService.exportOrderDetailReport(data, "Báo cáo chi tiết đơn hàng");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("filename", "order_detail_report.pdf");

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    @GetMapping("/day/pdf")
    public ResponseEntity<byte[]> getTodayReportPdf() throws Exception {
        List<OrderDetailsRequest> data = orderService.getTodayReport();
        byte[] pdf = pdfReportService.exportOrderDetailReport(data, "Báo cáo chi tiết đơn hàng trong ngày");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("filename", "order_today_report.pdf");

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    @GetMapping("/month/pdf")
    public ResponseEntity<byte[]> getMonthReportPdf() throws Exception {
        List<OrderDetailsRequest> data = orderService.getCurrentMonthReport();
        byte[] pdf = pdfReportService.exportOrderDetailReport(data, "Báo cáo chi tiết đơn hàng trong tháng");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("filename", "order_month_report.pdf");

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    @PostMapping("")
    public ApiResponse<String> clientOrder(@RequestBody OrderClientRequest orderClientRequest) {
        orderService.clientOrder(orderClientRequest);
        return ApiResponse.<String>builder()
                .result("Dat hang thanh cong")
                .build();

    }

    @PostMapping("/change-status/{orderId}")
    public ApiResponse<String> changeStatus(@PathVariable String orderId, @RequestBody @Valid OrderChangeStatusRequest request) {
        orderService.changeStatus(orderId, request);
        return ApiResponse.<String>builder()
                .result("Change status successfully")
                .build();
    }

}
