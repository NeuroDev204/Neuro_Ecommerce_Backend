package com.neuro.dto.response;


import com.neuro.dto.response.address.AddressResponse;
import com.neuro.dto.response.user.OrderUserResponse;
import com.neuro.entity.Address;
import com.neuro.entity.Order;
import com.neuro.entity.User;
import com.neuro.enums.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
public class OrderResponse {
    String orderId;
    double totalAmount;
    String orderStatus;
    String paymentStatus;
    String paymentMethod;
    AddressResponse shippingAddress;
    String createdAt;
    String updatedAt;
    int totalItems;
    OrderUserResponse user; // 🧩 thêm thông tin user
    List<OrderItemResponse> items;

    public static OrderResponse fromEntity(Order order) {
        int totalItems = order.getOrderDetails().stream()
                .mapToInt(od -> od.getQuantity())
                .sum();

        // 🧩 Map thông tin user
        var user = order.getUser();
        OrderUserResponse userResponse = OrderUserResponse.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .avatarUrl(user.getAvatarUrl())
                .build();

        // 🧩 Map danh sách sản phẩm trong đơn
        var items = order.getOrderDetails().stream().map(od -> {
            var thumbnail = od.getProduct()
                    .getProductImages()
                    .stream()
                    .filter(img -> img.isThumbnail())
                    .findFirst()
                    .map(img -> img.getImageUrl())
                    .orElse(null);

            return OrderItemResponse.builder()
                    .productId(od.getProduct().getProductId())
                    .productName(od.getProduct().getProductName())
                    .quantity(od.getQuantity())
                    .price(od.getPrice())
                    .imageUrl(thumbnail)
                    .build();
        }).collect(Collectors.toList());
        Address addr = order.getShippingAddress();

        AddressResponse addressResponse = null;
        if (addr != null) {
            addressResponse = AddressResponse.builder()
                    .addressId(addr.getAddressId())
                    .addressLine1(addr.getAddressLine1())
                    .addressLine2(addr.getAddressLine2())
                    .province(addr.getProvince())
                    .district(addr.getDistrict())
                    .ward(addr.getWard())
                    .defaultAddress(addr.isDefault())
                    .build();
        }

        // 🧩 Build lại response
        return OrderResponse.builder()
                .orderId(order.getOrderId())
                .totalAmount(order.getTotalAmount())
                .orderStatus(order.getOrderStatus().name())
                .paymentStatus(order.getPayment() != null ? order.getPayment().getStatus().name() : "UNKNOWN")
                .paymentMethod(order.getPayment() != null ? order.getPayment().getPaymentMethod() : "UNKNOWN")
                .createdAt(order.getCreatedAt().toString())
                .updatedAt(order.getUpdatedAt().toString())
                .totalItems(totalItems)
                .shippingAddress(addressResponse) // ✅ chỉ 1 địa chỉ từ order
                .user(OrderUserResponse.builder()
                        .userId(order.getUser().getUserId())
                        .name(order.getUser().getName())
                        .email(order.getUser().getEmail())
                        .phoneNumber(order.getUser().getPhoneNumber())
                        .avatarUrl(order.getUser().getAvatarUrl())
                        .build())
                .items(items)
                .build();
    }
}

