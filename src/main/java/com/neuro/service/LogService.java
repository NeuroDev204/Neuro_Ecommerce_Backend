package com.neuro.service;

import com.neuro.entity.Log;
import com.neuro.repository.LogRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LogService {
    LogRepository logRepository;

    public void saveLog(
            String userId, String action, String endpoint,
            String httpMethod, String message, Long durationMs) {
        Log log = Log.builder()
                .userId(userId)
                .action(action)
                .endpoint(endpoint)
                .httpMethod(httpMethod)
                .logMessage(message)
                .timestamp(LocalDateTime.now())
                .durationMs(durationMs)
                .build();
        logRepository.save(log);
    }

    @NonFinal
    @Value("${log.retentionDays}")
    int retentionDays;
    @Scheduled(cron = "0 0 0 * * ?")
    public void deleteOldLogs() {
        LocalDateTime threshold = LocalDateTime.now().minusDays(retentionDays);
        logRepository.deleteLogsOlderThan(threshold);
    }
}
