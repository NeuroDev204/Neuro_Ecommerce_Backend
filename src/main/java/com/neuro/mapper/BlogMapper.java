package com.neuro.mapper;


import com.neuro.dto.response.blog.BlogResponse;
import com.neuro.entity.Blog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")

public interface BlogMapper {
    BlogMapper INSTANCE = Mappers.getMapper(BlogMapper.class);

    @Mapping(source = "blogCategory.blogCategoryName", target = "blogCategoryName")
    @Mapping(source = "author.name", target = "authorName")
    BlogResponse toResponse(Blog blog);
}

