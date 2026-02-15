package com.neuro.mapper;


import com.neuro.dto.request.CategoryRequest;
import com.neuro.dto.response.CategoryResponse;
import com.neuro.dto.response.rating.RatingResponse;
import com.neuro.entity.Category;
import com.neuro.entity.Rating;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")

public interface RatingMapper {
    @Mapping(source = "ratingId", target = "ratingId")
    @Mapping(source = "user.userName", target = "userName")
    @Mapping(source = "product.productName", target = "productName")
    @Mapping(source = "rating", target = "rating")
    @Mapping(source = "comment", target = "comment")
    @Mapping(source = "createdAt", target = "createdAt", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Mapping(source = "parentRating.ratingId", target = "parentId")
    RatingResponse mapToResponse(Rating rating);
}
