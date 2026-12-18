package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.*;

import java.util.List;

public class TutoringOfferPatchRequest {

    @Pattern(regexp = "(?s).*\\S.*")
    @Size(max = 255)
    private String title;

    @Pattern(regexp = "(?s).*\\S.*")
    @Size(max = 2000)
    private String description;

    @Size(min = 1)
    private List<@NotBlank @Size(max = 255) String> tags;

    @Positive
    private Long ownerId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
