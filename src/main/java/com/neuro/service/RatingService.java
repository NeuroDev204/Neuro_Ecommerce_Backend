package com.neuro.service;

import com.neuro.dto.request.rating.RatingRequest;
import com.neuro.dto.response.rating.RatingResponse;
import com.neuro.entity.Product;
import com.neuro.entity.Rating;
import com.neuro.entity.User;
import com.neuro.exception.AppException;
import com.neuro.exception.ProductErrorCode;
import com.neuro.exception.RatingErrorCode;
import com.neuro.mapper.RatingMapper;
import com.neuro.repository.ProductRepository;
import com.neuro.repository.RatingRepository;
import com.neuro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RatingService {

    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final RatingMapper ratingMapper;

    public RatingResponse create(RatingRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new AppException(RatingErrorCode.USER_NOT_FOUND));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new AppException(RatingErrorCode.PRODUCT_NOT_FOUND));

        Rating rating = Rating.builder()
                .user(user)
                .product(product)
                .rating(request.getRating())
                .comment(request.getComment())
                .parentRating(request.getParentId() != null ?
                        ratingRepository.findById(request.getParentId()).orElse(null) : null)
                .build();

        Rating saved = ratingRepository.save(rating);
        return ratingMapper.mapToResponse(saved);
    }

    public List<RatingResponse> getAll() {
        return ratingRepository.findAll().stream()
                .map(ratingMapper::mapToResponse)
                .collect(Collectors.toList());
    }
    public RatingResponse getById(Integer id) {
        Rating rating = ratingRepository.findById(id)
                .orElseThrow(() -> new  AppException(RatingErrorCode.RATING_NOT_FOUND));
        return ratingMapper.mapToResponse(rating);
    }
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")

    public RatingResponse update(Integer id, RatingRequest request) {
        Rating rating = ratingRepository.findById(id)
                .orElseThrow(() -> new  AppException(RatingErrorCode.RATING_NOT_FOUND));

        if (request.getRating() != null) rating.setRating(request.getRating());
        if (request.getComment() != null) rating.setComment(request.getComment());

        Rating updated = ratingRepository.save(rating);
        return ratingMapper.mapToResponse(updated);
    }

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public void delete(Integer id) {
        ratingRepository.deleteById(id);
    }
}