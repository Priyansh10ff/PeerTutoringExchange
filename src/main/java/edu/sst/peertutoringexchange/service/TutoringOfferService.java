package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TutoringOfferService {

    private final TutoringOfferRepository offers;
    private final TutorProfileRepository profiles;

    public TutoringOfferService(TutoringOfferRepository offers, TutorProfileRepository profiles) {
        this.offers = offers;
        this.profiles = profiles;
    }

    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        TutoringOffer offer = new TutoringOffer();
        offer.setTitle(request.getTitle());
        offer.setDescription(request.getDescription());
        offer.setTags(request.getTags());
        offer.setOwner(getOwner(request.getOwnerId()));
        return toResponse(offers.save(offer));
    }

    public List<TutoringOfferResponse> findAll() {
        return toResponses(offers.findAll());
    }

    public TutoringOfferResponse findById(Long id) {
        return toResponse(getOffer(id));
    }

    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = getOffer(id);
        offer.setTitle(request.getTitle());
        offer.setDescription(request.getDescription());
        offer.setTags(request.getTags());
        offer.setOwner(getOwner(request.getOwnerId()));
        return toResponse(offers.save(offer));
    }

    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = getOffer(id);
        if (request.getTitle() != null) {
            offer.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            offer.setDescription(request.getDescription());
        }
        if (request.getTags() != null) {
            offer.setTags(request.getTags());
        }
        if (request.getOwnerId() != null) {
            offer.setOwner(getOwner(request.getOwnerId()));
        }
        return toResponse(offers.save(offer));
    }

    public List<TutoringOfferResponse> searchByTag(String tag) {
        if (tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A tag is required");
        }
        return toResponses(offers.findDistinctByTag(tag));
    }

    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        getOwner(ownerId);
        return toResponses(offers.findByOwner_Id(ownerId));
    }

    private TutorProfile getOwner(Long ownerId) {
        Optional<TutorProfile> owner = profiles.findById(ownerId);
        if (owner.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found");
        }
        return owner.get();
    }

    private TutoringOffer getOffer(Long id) {
        Optional<TutoringOffer> offer = offers.findById(id);
        if (offer.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutoring offer not found");
        }
        return offer.get();
    }

    private TutoringOfferResponse toResponse(TutoringOffer offer) {
        return new TutoringOfferResponse(offer.getId(), offer.getTitle(), offer.getDescription(),
                new ArrayList<>(offer.getTags()), offer.getOwner().getId());
    }

    private List<TutoringOfferResponse> toResponses(List<TutoringOffer> records) {
        List<TutoringOfferResponse> result = new ArrayList<>();
        for (TutoringOffer offer : records) {
            result.add(toResponse(offer));
        }
        return result;
    }
}
