package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.model.CustomerProfile;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CustomerProfileService {

    private final CustomerProfileRepository customerProfileRepository;

    public CustomerProfileService(CustomerProfileRepository customerProfileRepository) {
        this.customerProfileRepository = customerProfileRepository;
    }

    public CustomerProfileResponse create(CustomerProfileCreateRequest request) {
        String name = normalizeRequiredText(request.getCustomerName(), "customerName");
        String email = normalizeRequiredText(request.getEmail(), "email");
        String area = normalizeRequiredText(request.getServiceAreaDescription(), "serviceAreaDescription");
        List<String> tags = normalizeTags(request.getTags());

        ensureEmailAvailable(email, null);

        CustomerProfile profile = new CustomerProfile();
        profile.setCustomerName(name);
        profile.setEmail(email);
        profile.setServiceAreaDescription(area);
        profile.setTags(tags);

        CustomerProfile saved = customerProfileRepository.saveAndFlush(profile);
        return CustomerProfileResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<CustomerProfileResponse> findAll() {
        return customerProfileRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(CustomerProfileResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerProfileResponse findById(Long id) {
        CustomerProfile profile = findEntityById(id);
        return CustomerProfileResponse.from(profile);
    }

    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request) {
        CustomerProfile profile = findEntityById(id);

        String name = normalizeRequiredText(request.getCustomerName(), "customerName");
        String email = normalizeRequiredText(request.getEmail(), "email");
        String area = normalizeRequiredText(request.getServiceAreaDescription(), "serviceAreaDescription");
        List<String> tags = normalizeTags(request.getTags());

        ensureEmailAvailable(email, id);

        profile.setCustomerName(name);
        profile.setEmail(email);
        profile.setServiceAreaDescription(area);
        profile.setTags(tags);

        CustomerProfile saved = customerProfileRepository.saveAndFlush(profile);
        return CustomerProfileResponse.from(saved);
    }

    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request) {
        CustomerProfile profile = findEntityById(id);

        if (request.getCustomerName() != null) {
            profile.setCustomerName(normalizeRequiredText(request.getCustomerName(), "customerName"));
        }
        if (request.getEmail() != null) {
            String email = normalizeRequiredText(request.getEmail(), "email");
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.getServiceAreaDescription() != null) {
            profile.setServiceAreaDescription(
                    normalizeRequiredText(request.getServiceAreaDescription(), "serviceAreaDescription")
            );
        }
        if (request.getTags() != null) {
            profile.setTags(normalizeTags(request.getTags()));
        }

        CustomerProfile saved = customerProfileRepository.saveAndFlush(profile);
        return CustomerProfileResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<CustomerProfileResponse> searchByTag(String tag) {
        String normalizedTag = normalizeRequiredText(tag, "tag");
        return customerProfileRepository.findDistinctByTag(normalizedTag)
                .stream()
                .map(CustomerProfileResponse::from)
                .toList();
    }

    private CustomerProfile findEntityById(Long id) {
        return customerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer profile not found with id: " + id
                ));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        Optional<CustomerProfile> existing = customerProfileRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent() && !existing.get().getId().equals(currentProfileId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A customer profile with email '" + email + "' already exists"
            );
        }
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
