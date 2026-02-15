package com.neuro.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Table(name = "logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder

public class Log {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String logId;

    @Column(nullable = false)
    String action;

    @Column(name = "user_id")
    String userId;

    @Column(name = "endpoint", nullable = false)
    String endpoint;

    @Column(name = "http_method", nullable = false)
    String httpMethod;

    @Column(name = "log_message", columnDefinition = "TEXT")
    String logMessage;

    @Column(name = "timestamp", nullable = false)
    LocalDateTime timestamp;

    @Column(name = "duration_ms")
    Long durationMs;
}
