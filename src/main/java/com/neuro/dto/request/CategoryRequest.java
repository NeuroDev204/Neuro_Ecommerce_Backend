package com.neuro.dto.request;

import com.neuro.enums.CategoryStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryRequest {
    @NotBlank
    private String categoryName;

    private String slug;

    @NotNull
    private CategoryStatus categoryStatus;

    private String description;
}
