package com.neuro.mapper;

import com.neuro.dto.request.blog.TagRequest;
import com.neuro.dto.response.blog.TagResponse;
import com.neuro.entity.Tag;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.lang.annotation.Target;

@Mapper(componentModel = "spring")
public interface TagMapper {
    TagResponse toTagResponse(Tag tag);
    Tag toTag(TagRequest tag);
    void updateTag(@MappingTarget Tag tag, TagRequest tagRequest);
}
