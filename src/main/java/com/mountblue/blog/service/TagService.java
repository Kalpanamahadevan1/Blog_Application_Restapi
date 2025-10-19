package com.mountblue.blog.service;

import com.mountblue.blog.entity.Tag;
import com.mountblue.blog.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TagService {

    @Autowired
    private TagRepository tagRepository;

    public List<Tag> getAllTags() {
        return tagRepository.findAll(Sort.by("name").ascending());
    }

    public Page<Tag> getAllTagsPaginated(int page, int size, String sortBy, String sortOrder) {
        Sort sort = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return tagRepository.findAll(pageable);
    }

    public Optional<Tag> getTagById(Long id) {
        return tagRepository.findById(id);
    }

    public Optional<Tag> getTagByName(String name) {
        return tagRepository.findByName(name);
    }

    @Transactional
    public Tag createTag(String tagName) {
        if (tagName == null || tagName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tag name cannot be empty");
        }

        String trimmedName = tagName.trim();

        if (tagRepository.existsByName(trimmedName)) {
            throw new RuntimeException("Tag with name '" + trimmedName + "' already exists");
        }

        Tag tag = new Tag();
        tag.setName(trimmedName);
        return tagRepository.save(tag);
    }

    @Transactional
    public Tag updateTag(Long id, String newName) {
        if (newName == null || newName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tag name cannot be empty");
        }

        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tag not found with id: " + id));

        String trimmedName = newName.trim();

        // Check if another tag with the same name exists
        Optional<Tag> existingTag = tagRepository.findByName(trimmedName);
        if (existingTag.isPresent() && !existingTag.get().getId().equals(id)) {
            throw new RuntimeException("Tag with name '" + trimmedName + "' already exists");
        }

        tag.setName(trimmedName);
        return tagRepository.save(tag);
    }

    @Transactional
    public void deleteTag(Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tag not found with id: " + id));

        // Check if tag is being used by any posts
        if (!tag.getPosts().isEmpty()) {
            throw new RuntimeException("Cannot delete tag '" + tag.getName() +
                    "' as it is being used by " + tag.getPosts().size() + " post(s)");
        }

        tagRepository.deleteById(id);
    }

    @Transactional
    public void forceDeleteTag(Long id) {
        // Force delete even if tag is being used by posts
        // The many-to-many relationship will be automatically handled
        if (!tagRepository.existsById(id)) {
            throw new RuntimeException("Tag not found with id: " + id);
        }
        tagRepository.deleteById(id);
    }

    public boolean tagExists(String name) {
        return tagRepository.existsByName(name);
    }

    public long countTags() {
        return tagRepository.count();
    }
}