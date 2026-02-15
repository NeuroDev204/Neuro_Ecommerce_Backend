package com.neuro.controller;

import com.neuro.dto.response.ApiResponse;
import com.neuro.entity.Log;
import com.neuro.repository.LogRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/logs")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LogController {
    LogRepository logRepository;


    @GetMapping("")
    @PostAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<Log>> getAllLogs() {
        List<Log> logs = logRepository.findAll();
        return ApiResponse.<List<Log>>builder()
                .result(logs)
                .build();
    }

}
