package com.neuro.service;

import com.neuro.dto.request.order.*;
import com.neuro.dto.response.OrderResponse;
import com.neuro.entity.*;
import com.neuro.enums.OrderStatus;
import com.neuro.enums.PaymentStatus;
import com.neuro.exception.AppException;
import com.neuro.exception.InValidErrorCode;
import com.neuro.exception.UserErrorCode;
import com.neuro.repository.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.scope.ScopedProxyUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderService {
    private final OrderRepository orderRepository;
    private  final UserRepository userRepository;
    private  final CartItemRepository cartItemRepository;
    private final AddressRepository addressRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;


    public List<OrderSummaryRequest> getReportByDay() {
        return orderRepository.countOrdersByDay().stream()
                .map(row -> OrderSummaryRequest.builder()
                        .period(row[0].toString())
                        .totalOrders(((Number) row[1]).longValue())
                        .totalProducts(0L)
                        .totalRevenue(row[2] != null ? ((Number) row[2]).doubleValue() : 0.0)
                        .build())
                .toList();
    }
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public List<OrderSummaryRequest> getReportByMonth() {
        return orderRepository.countOrdersByMonth().stream()
                .map(row -> OrderSummaryRequest.builder()
                        .period(row[0] + "-" + row[1]) // Năm-Tháng
                        .totalOrders(((Number) row[2]).longValue())
                        .totalProducts(0L)
                        .totalRevenue(row[3] != null ? ((Number) row[3]).doubleValue() : 0.0)
                        .build())
                .toList();
    }
    public List<OrderDetailsRequest> getTodayReport() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1).minusNanos(1);
        return getDetailReport(start, end);
    }

    public List<OrderDetailsRequest> getCurrentMonthReport() {
        LocalDate firstDay = LocalDate.now().withDayOfMonth(1);
        LocalDateTime start = firstDay.atStartOfDay();
        LocalDateTime end = firstDay.plusMonths(1).atStartOfDay().minusNanos(1);
        return getDetailReport(start, end);
    }

    public List<OrderSummaryRequest> getReportByYear() {
        return orderRepository.countOrdersByYear().stream()
                .map(row -> OrderSummaryRequest.builder()
                        .period(row[0].toString())
                        .totalOrders(((Number) row[1]).longValue())
                        .totalProducts(0L)
                        .totalRevenue(row[2] != null ? ((Number) row[2]).doubleValue() : 0.0)
                        .build())
                .toList();
    }

    public List<OrderDetailsRequest> getDetailReport(LocalDateTime start, LocalDateTime end) {
        List<Order> orders = orderRepository.findCompletedOrdersBetween(start, end);

        return orders.stream().map(order -> OrderDetailsRequest.builder()
                .orderId(order.getOrderId())
                .createdAt(order.getCreatedAt().toString())
                .customerName(order.getUser().getName())
                .customerEmail(order.getUser().getEmail())
                .phoneNumber(order.getUser().getPhoneNumber())
                .totalAmount(order.getTotalAmount())
                .status(order.getOrderStatus().name())
                .items(order.getOrderDetails().stream()
                        .map(item -> new OrderItemRequest(
                                item.getProduct().getProductName(),
                                item.getQuantity(),
                                item.getPrice(),
                                item.getProduct().getQuantity() * item.getProduct().getPrice()
                        ))
                        .toList())
                .build()).toList();
    }

//    private final OrderRepository orderRepository;

    // ✅ Lấy tất cả orders của user đang đăng nhập (có phân trang)
    public Page<OrderResponse> getMyOrders(Pageable pageable) {
        // 1️⃣ Lấy userId từ context
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();

        // 2️⃣ Kiểm tra user có tồn tại
        if (!userRepository.existsById(userId)) {
            throw new AppException(UserErrorCode.USER_NOT_EXISTED);
        }

        // 3️⃣ Truy vấn phân trang theo userId
        Page<Order> orders = orderRepository.findByUser_UserId(userId, pageable);

        // 4️⃣ Convert sang DTO
        return orders.map(OrderResponse::fromEntity);
    }


    // ✅ Lấy chi tiết 1 order theo ID (vẫn của user hiện tại)
    @Transactional(readOnly = true)
    public OrderResponse getOrderDetail(String orderId) {
        // Lấy id user hiện tại
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();

        // Lấy order theo id
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));

        // Kiểm tra quyền sở hữu
        if (!order.getUser().getUserId().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền truy cập đơn hàng này");
        }

        // Trả về chi tiết order (bao gồm list sản phẩm trong đó)
        return OrderResponse.fromEntity(order);
    }

    // ✅ Admin: lấy tất cả orders có phân trang
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable).map(OrderResponse::fromEntity);
    }

    public void clientOrder (OrderClientRequest orderClientRequest) {
        var context = SecurityContextHolder.getContext();
        String id = context.getAuthentication().getName();
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));

        Address address = addressRepository.findByUserUserIdAndIsDefaultTrue(user.getUserId())
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_ADDRESS));

        List<String> productIdsToCheckout = orderClientRequest.getProductIds();

        Order order = new Order();
        Set<OrderDetails> orderDetails = new HashSet<>();
        List<Cart_Items> itemsToCheckout = new ArrayList<>();
        Double totalAmount = 0D;

        for (Cart_Items item : user.getCartItems()) {
            boolean shouldCheckout = productIdsToCheckout == null
                    || productIdsToCheckout.isEmpty()
                    || productIdsToCheckout.contains(item.getProduct().getProductId());

            if (shouldCheckout && item.getProduct().getQuantity() >= item.getQuantity()) {
                OrderDetails orderDetail = new OrderDetails();
                orderDetail.setPrice(item.getProduct().getPrice());
                orderDetail.setQuantity(item.getQuantity());
                orderDetail.setProduct(item.getProduct());
                orderDetail.setOrder(order);
                orderDetails.add(orderDetail);

                totalAmount += item.getProduct().getPrice() * item.getQuantity();

                // ✅ LƯU LẠI ITEM ĐỂ XÓA SAU
                itemsToCheckout.add(item);
            }
        }

        if (orderDetails.isEmpty()) {
            throw new AppException(UserErrorCode.USER_CART_EMPTY);
        }

        // Tạo order
        order.setCreatedAt(LocalDateTime.now());
        order.setUser(user);
        order.setOrderStatus(OrderStatus.PENDING);
        order.setOrderDetails(orderDetails);
        order.setUpdatedAt(LocalDateTime.now());
        order.setTotalAmount(totalAmount);
        order.setShippingAddress(address);

        // Tạo payment
        Payment payment = new Payment();
        payment.setAmount(totalAmount);
        payment.setPaymentMethod(orderClientRequest.getMethodPayment());
        payment.setCurrency("VND");
        payment.setStatus(PaymentStatus.PENDING);
        order.setPayment(payment);

        paymentRepository.save(payment);
        orderRepository.save(order);

        // ✅ CHỈ GIẢM SỐ LƯỢNG VÀ XÓA ITEMS ĐÃ CHECKOUT
        for (Cart_Items item : itemsToCheckout) {
            // Giảm số lượng sản phẩm
            Product product = item.getProduct();
            product.setQuantity(product.getQuantity() - item.getQuantity());
            productRepository.save(product);

            // ✅ CHỈ XÓA ITEM NÀY KHỎI GIỎ HÀNG
            cartItemRepository.delete(item);
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public  void changeStatus (String orderId, OrderChangeStatusRequest request) {

        Order order = orderRepository.findById(orderId).orElseThrow(() -> new AppException(InValidErrorCode.NOT_FOUND));
        order.setOrderStatus(request.getOrderStatus());
        orderRepository.save(order);
    }



}
