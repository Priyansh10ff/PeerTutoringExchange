package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.entity.TutorProfile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class TutorProfileController {

    private final List<TutorProfile> profiles = new ArrayList<>();
    private long nextId = 1;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TutorProfile create(@RequestBody TutorProfile profile) {
        validate(profile, null);
        profile.setId(nextId++);
        profiles.add(profile);
        return profile;
    }

    @GetMapping
    public List<TutorProfile> findAll() {
        return profiles;
    }

    @GetMapping("/{id}")
    public TutorProfile findById(@PathVariable Long id) {
        for (TutorProfile profile : profiles) {
            if (profile.getId().equals(id)) {
                return profile;
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found");
    }

    @PutMapping("/{id}")
    public TutorProfile replace(@PathVariable Long id, @RequestBody TutorProfile profile) {
        TutorProfile existing = findById(id);
        validate(profile, id);

        existing.setName(profile.getName());
        existing.setEmail(profile.getEmail());
        existing.setBio(profile.getBio());
        existing.setTags(profile.getTags());
        return existing;
    }

    @PatchMapping("/{id}")
    public TutorProfile patch(@PathVariable Long id, @RequestBody TutorProfile changes) {
        TutorProfile existing = findById(id);

        // Missing or null fields keep their current values.
        if (changes.getName() == null) {
            changes.setName(existing.getName());
        }
        if (changes.getEmail() == null) {
            changes.setEmail(existing.getEmail());
        }
        if (changes.getBio() == null) {
            changes.setBio(existing.getBio());
        }
        if (changes.getTags() == null) {
            changes.setTags(existing.getTags());
        }

        return replace(id, changes);
    }

    @GetMapping("/search")
    public List<TutorProfile> searchByTag(@RequestParam String tag) {
        if (tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a tag");
        }

        List<TutorProfile> matches = new ArrayList<>();
        for (TutorProfile profile : profiles) {
            for (String subject : profile.getTags()) {
                if (subject.equalsIgnoreCase(tag)) {
                    matches.add(profile);
                    break;
                }
            }
        }
        return matches;
    }

    private void validate(TutorProfile profile, Long currentId) {
        if (profile.getName() == null || profile.getName().isBlank()
                || profile.getEmail() == null || !profile.getEmail().contains("@")
                || profile.getBio() == null || profile.getTags() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid profile details");
        }

        for (String tag : profile.getTags()) {
            if (tag == null || tag.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid tag");
            }
        }

        // When updating, the tutor can keep their own email.
        for (TutorProfile other : profiles) {
            if (!other.getId().equals(currentId) && other.getEmail().equalsIgnoreCase(profile.getEmail())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
            }
        }
    }
}
