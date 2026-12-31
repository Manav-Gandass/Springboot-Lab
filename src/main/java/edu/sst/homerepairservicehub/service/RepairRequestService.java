package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.model.CustomerProfile;
import edu.sst.homerepairservicehub.model.RepairRequest;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class RepairRequestService {

    private final RepairRequestRepository repairRequestRepository;
    private final CustomerProfileRepository customerProfileRepository;

    public RepairRequestService(
            RepairRequestRepository repairRequestRepository,
            CustomerProfileRepository customerProfileRepository) {
        this.repairRequestRepository = repairRequestRepository;
        this.customerProfileRepository = customerProfileRepository;
    }

    public RepairRequestResponse create(RepairRequestCreateRequest request) {
        String title = normalizeRequiredText(request.getTitle(), "title");
        String description = normalizeRequiredText(request.getDescription(), "description");
        CustomerProfile owner = findOwnerById(request.getOwnerId());
        List<String> tags = normalizeTags(request.getTags());

        RepairRequest entity = new RepairRequest();
        entity.setTitle(title);
        entity.setDescription(description);
        entity.setTags(tags);
        entity.setOwner(owner);

        RepairRequest saved = repairRequestRepository.saveAndFlush(entity);
        return RepairRequestResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findAll() {
        return repairRequestRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(RepairRequestResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public RepairRequestResponse findById(Long id) {
        RepairRequest entity = findEntityById(id);
        return RepairRequestResponse.from(entity);
    }

    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request) {
        RepairRequest entity = findEntityById(id);

        String title = normalizeRequiredText(request.getTitle(), "title");
        String description = normalizeRequiredText(request.getDescription(), "description");
        CustomerProfile owner = findOwnerById(request.getOwnerId());
        List<String> tags = normalizeTags(request.getTags());

        entity.setTitle(title);
        entity.setDescription(description);
        entity.setTags(tags);
        entity.setOwner(owner);

        RepairRequest saved = repairRequestRepository.saveAndFlush(entity);
        return RepairRequestResponse.from(saved);
    }

    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest request) {
        RepairRequest entity = findEntityById(id);

        if (request.getTitle() != null) {
            entity.setTitle(normalizeRequiredText(request.getTitle(), "title"));
        }
        if (request.getDescription() != null) {
            entity.setDescription(normalizeRequiredText(request.getDescription(), "description"));
        }
        if (request.getTags() != null) {
            entity.setTags(normalizeTags(request.getTags()));
        }
        if (request.getOwnerId() != null) {
            entity.setOwner(findOwnerById(request.getOwnerId()));
        }

        RepairRequest saved = repairRequestRepository.saveAndFlush(entity);
        return RepairRequestResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> searchByTag(String tag) {
        String normalizedTag = normalizeRequiredText(tag, "tag");
        return repairRequestRepository.findDistinctByTag(normalizedTag)
                .stream()
                .map(RepairRequestResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findByOwnerId(Long ownerId) {
        if (!customerProfileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Customer profile not found with id: " + ownerId
            );
        }
        return repairRequestRepository.findByOwner_IdOrderByIdAsc(ownerId)
                .stream()
                .map(RepairRequestResponse::from)
                .toList();
    }

    private RepairRequest findEntityById(Long id) {
        return repairRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Repair request not found with id: " + id
                ));
    }

    private CustomerProfile findOwnerById(Long ownerId) {
        if (ownerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }
        return customerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer profile not found with id: " + ownerId
                ));
    }

    private String normalizeRequiredText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be blank");
        }
        return value.trim();
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null) {
            return Collections.emptyList();
        }
        return tags.stream()
                .filter(tag -> tag != null && !tag.trim().isEmpty())
                .map(String::trim)
                .toList();
    }
}
