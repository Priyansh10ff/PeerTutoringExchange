package edu.sst.peertutoringexchange.dto;

import java.util.List;

public class TutorProfileResponse {

    private final Long id;

    private final String name;

    private final String email;

    private final String bio;

    private final List<String> tags;

    public TutorProfileResponse(Long id, String name, String email, String bio, List<String> tags) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.tags = tags;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getBio() {
        return bio;
    }

    public List<String> getTags() {
        return tags;
    }
}
