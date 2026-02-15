package com.neuro.dto.request.order;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderClientRequest {
    @NotBlank(message = "NOT_BLANK")
    String methodPayment;
    private List<String> productIds;
}
