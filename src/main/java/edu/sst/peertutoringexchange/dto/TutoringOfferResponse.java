package edu.sst.peertutoringexchange.dto;

import java.util.List;

public class TutoringOfferResponse {

    private final Long id;

    private final String title;

    private final String description;

    private final List<String> tags;

    private final Long ownerId;

    public TutoringOfferResponse(Long id, String title, String description, List<String> tags, Long ownerId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.tags = tags;
        this.ownerId = ownerId;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getTags() {
        return tags;
    }

    public Long getOwnerId() {
        return ownerId;
    }
}
