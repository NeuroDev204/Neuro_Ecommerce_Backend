package com.neuro.dto.response.statistic;


import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserStatisticsResponse {
    long totalUsers;
    long activeUsers;
    long inactiveUsers;
    long newUsersThisMonth;
}

