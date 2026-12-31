package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPageResponse;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.model.CustomerProfile;
import edu.sst.homerepairservicehub.model.RepairRequest;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
        String title = ServiceSupport.normalizeRequiredText(request.getTitle(), "title");
        String description = ServiceSupport.normalizeRequiredText(request.getDescription(), "description");
        CustomerProfile owner = findOwnerById(request.getOwnerId());
        List<String> tags = ServiceSupport.normalizeTags(request.getTags());

        RepairRequest entity = new RepairRequest();
        entity.setTitle(title);
        entity.setDescription(description);
        entity.setTags(tags);
        entity.setOwner(owner);

        RepairRequest saved = repairRequestRepository.saveAndFlush(entity);
        return RepairRequestResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public RepairRequestPageResponse findAll(int page, int size) {
        Pageable pageable = ServiceSupport.buildPageable(page, size);
        Page<RepairRequest> result = repairRequestRepository.findAll(pageable);
        return RepairRequestPageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public RepairRequestResponse findById(Long id) {
        RepairRequest entity = findEntityById(id);
        return RepairRequestResponse.from(entity);
    }

    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request) {
        RepairRequest entity = findEntityById(id);

        String title = ServiceSupport.normalizeRequiredText(request.getTitle(), "title");
        String description = ServiceSupport.normalizeRequiredText(request.getDescription(), "description");
        CustomerProfile owner = findOwnerById(request.getOwnerId());
        List<String> tags = ServiceSupport.normalizeTags(request.getTags());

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
            entity.setTitle(ServiceSupport.normalizeRequiredText(request.getTitle(), "title"));
        }
        if (request.getDescription() != null) {
            entity.setDescription(ServiceSupport.normalizeRequiredText(request.getDescription(), "description"));
        }
        if (request.getTags() != null) {
            entity.setTags(ServiceSupport.normalizeTags(request.getTags()));
        }
        if (request.getOwnerId() != null) {
            entity.setOwner(findOwnerById(request.getOwnerId()));
        }

        RepairRequest saved = repairRequestRepository.saveAndFlush(entity);
        return RepairRequestResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public RepairRequestPageResponse searchByTag(String tag, int page, int size) {
        String normalizedTag = ServiceSupport.normalizeRequiredText(tag, "tag");
        Pageable pageable = ServiceSupport.buildPageable(page, size);
        Page<RepairRequest> result = repairRequestRepository.findDistinctByTag(normalizedTag, pageable);
        return RepairRequestPageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public RepairRequestPageResponse findByOwnerId(Long ownerId, int page, int size) {
        if (!customerProfileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Customer profile not found with id: " + ownerId
            );
        }
        Pageable pageable = ServiceSupport.buildPageable(page, size);
        Page<RepairRequest> result = repairRequestRepository.findByOwner_Id(ownerId, pageable);
        return RepairRequestPageResponse.from(result);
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
}
