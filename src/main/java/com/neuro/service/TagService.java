package com.neuro.service;
import com.neuro.dto.request.blog.TagRequest;
import com.neuro.dto.response.blog.TagResponse;
import com.neuro.entity.Tag;
import com.neuro.exception.AppException;
import com.neuro.exception.InValidErrorCode;
import com.neuro.mapper.TagMapper;
import com.neuro.repository.TagRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TagService {
    TagRepository tagRepository;
    TagMapper tagMapper;

    @PreAuthorize("hasRole('ADMIN')")
    public Page<TagResponse> getAllTags (int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<Tag> tags = tagRepository.findAll(pageable);

        return  tags.map(tagMapper::toTagResponse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public TagResponse getTagById (int tagId) {
        Tag tags = tagRepository.findById(tagId).orElseThrow(() -> new AppException(InValidErrorCode.NOT_FOUND));
        return tagMapper.toTagResponse(tags);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public TagResponse getTagBySlug (String tagSlug) {
        Tag tags = tagRepository.findBySlug(tagSlug).orElseThrow(() -> new AppException(InValidErrorCode.NOT_FOUND));
        return tagMapper.toTagResponse(tags);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public TagResponse addTag (TagRequest tagRequest) {
        Tag tag = tagMapper.toTag(tagRequest);
        tag = tagRepository.save(tag);
        return tagMapper.toTagResponse(tag);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public TagResponse updateTag (int tagId, TagRequest tagRequest) {
        Tag tag = tagRepository.findById(tagId).orElseThrow(() -> new AppException(InValidErrorCode.NOT_FOUND));
        tagMapper.updateTag(tag, tagRequest);
        tagRepository.save(tag);
        return tagMapper.toTagResponse(tag);
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteTag (int tagId) {
        Tag tag = tagRepository.findById(tagId).orElseThrow(() -> new AppException(InValidErrorCode.NOT_FOUND));
        tagRepository.delete(tag);
        return "Deleted Tag successfully";
    }

}
