package com.neuro.controller;


import com.neuro.dto.request.rating.RatingRequest;
import com.neuro.dto.response.rating.RatingResponse;
import com.neuro.service.RatingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ratings")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    @PostMapping
    public ResponseEntity<RatingResponse> create(@RequestBody RatingRequest request) {
        return ResponseEntity.ok(ratingService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<RatingResponse>> getAll() {
        return ResponseEntity.ok(ratingService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RatingResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(ratingService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RatingResponse> update(@PathVariable Integer id, @RequestBody RatingRequest request) {
        return ResponseEntity.ok(ratingService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        ratingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

