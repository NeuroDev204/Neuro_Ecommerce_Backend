package com.neuro.dto.response.statistic;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RevenueByDateResponse {
    LocalDate date;
    double revenue;
    long orderCount;
}
