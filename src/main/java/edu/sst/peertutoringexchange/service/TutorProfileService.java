package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Transactional
public class TutorProfileService {

    private final TutorProfileRepository profiles;

    public TutorProfileService(TutorProfileRepository profiles) {
        this.profiles = profiles;
    }

    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        TutorProfile profile = new TutorProfile();
        profile.setName(request.getName());
        profile.setEmail(checkEmail(request.getEmail(), null));
        profile.setBio(request.getBio());
        profile.setTags(request.getTags());
        return toResponse(profiles.save(profile));
    }

    public List<TutorProfileResponse> findAll() {
        return toResponses(profiles.findAll());
    }

    public TutorProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = getProfile(id);
        profile.setName(request.getName());
        profile.setEmail(checkEmail(request.getEmail(), id));
        profile.setBio(request.getBio());
        profile.setTags(request.getTags());
        return toResponse(profiles.save(profile));
    }

    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = getProfile(id);
        if (request.getName() != null) {
            profile.setName(request.getName());
        }
        if (request.getEmail() != null) {
            profile.setEmail(checkEmail(request.getEmail(), id));
        }
        if (request.getBio() != null) {
            profile.setBio(request.getBio());
        }
        if (request.getTags() != null) {
            profile.setTags(request.getTags());
        }
        return toResponse(profiles.save(profile));
    }

    public List<TutorProfileResponse> searchByTag(String tag) {
        if (tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A tag is required");
        }
        return toResponses(profiles.findDistinctByTag(tag));
    }

    private TutorProfile getProfile(Long id) {
        Optional<TutorProfile> profile = profiles.findById(id);
        if (profile.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found");
        }
        return profile.get();
    }

    private String checkEmail(String email, Long currentId) {
        Optional<TutorProfile> match = profiles.findByEmailIgnoreCase(email);
        // A tutor can keep their own email when updating a profile.
        if (match.isPresent() && !match.get().getId().equals(currentId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
        }
        return email.toLowerCase(Locale.ROOT);
    }

    private TutorProfileResponse toResponse(TutorProfile profile) {
        return new TutorProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getBio(), new ArrayList<>(profile.getTags()));
    }

    private List<TutorProfileResponse> toResponses(List<TutorProfile> records) {
        List<TutorProfileResponse> result = new ArrayList<>();
        for (TutorProfile profile : records) {
            result.add(toResponse(profile));
        }
        return result;
    }
}
