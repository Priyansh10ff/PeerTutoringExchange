package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.*;

import java.util.List;

public class TutorProfilePatchRequest {

    @Pattern(regexp = "(?s).*\\S.*")
    @Size(max = 255)
    private String name;

    @Pattern(regexp = "(?s).*\\S.*")
    @Email
    @Size(max = 255)
    private String email;

    @Pattern(regexp = "(?s).*\\S.*")
    @Size(max = 2000)
    private String bio;

    @Size(min = 1)
    private List<@NotBlank @Size(max = 255) String> tags;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
