package com.neuro.dto.request.order;


import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderItemClientRequest {

    @NotBlank(message = "NOT_BLANK")
    String productId;

    int quantity;

}
