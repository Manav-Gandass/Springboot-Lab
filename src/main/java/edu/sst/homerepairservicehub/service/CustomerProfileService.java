package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePageResponse;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.exception.CustomerProfileNotFoundException;
import edu.sst.homerepairservicehub.exception.DuplicateCustomerProfileEmailException;
import edu.sst.homerepairservicehub.model.CustomerProfile;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        String name = ServiceSupport.normalizeRequiredText(request.getCustomerName(), "customerName");
        String email = ServiceSupport.normalizeRequiredText(request.getEmail(), "email");
        String area = ServiceSupport.normalizeRequiredText(request.getServiceAreaDescription(), "serviceAreaDescription");
        List<String> tags = ServiceSupport.normalizeTags(request.getTags());

        ensureEmailAvailable(email, null);

        CustomerProfile profile = new CustomerProfile();
        profile.setCustomerName(name);
        profile.setEmail(email);
        profile.setServiceAreaDescription(area);
        profile.setTags(tags);

        return CustomerProfileResponse.from(saveWithEmailConflictTranslation(profile, email));
    }

    @Transactional(readOnly = true)
    public CustomerProfilePageResponse findAll(int page, int size) {
        Pageable pageable = ServiceSupport.buildPageable(page, size);
        Page<CustomerProfile> result = customerProfileRepository.findAll(pageable);
        return CustomerProfilePageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public CustomerProfileResponse findById(Long id) {
        CustomerProfile profile = findEntityById(id);
        return CustomerProfileResponse.from(profile);
    }

    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request) {
        CustomerProfile profile = findEntityById(id);

        String name = ServiceSupport.normalizeRequiredText(request.getCustomerName(), "customerName");
        String email = ServiceSupport.normalizeRequiredText(request.getEmail(), "email");
        String area = ServiceSupport.normalizeRequiredText(request.getServiceAreaDescription(), "serviceAreaDescription");
        List<String> tags = ServiceSupport.normalizeTags(request.getTags());

        ensureEmailAvailable(email, id);

        profile.setCustomerName(name);
        profile.setEmail(email);
        profile.setServiceAreaDescription(area);
        profile.setTags(tags);

        return CustomerProfileResponse.from(saveWithEmailConflictTranslation(profile, email));
    }

    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request) {
        CustomerProfile profile = findEntityById(id);

        if (request.getCustomerName() != null) {
            profile.setCustomerName(ServiceSupport.normalizeRequiredText(request.getCustomerName(), "customerName"));
        }
        if (request.getEmail() != null) {
            String email = ServiceSupport.normalizeRequiredText(request.getEmail(), "email");
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.getServiceAreaDescription() != null) {
            profile.setServiceAreaDescription(
                    ServiceSupport.normalizeRequiredText(request.getServiceAreaDescription(), "serviceAreaDescription")
            );
        }
        if (request.getTags() != null) {
            profile.setTags(ServiceSupport.normalizeTags(request.getTags()));
        }

        return CustomerProfileResponse.from(saveWithEmailConflictTranslation(profile, profile.getEmail()));
    }

    @Transactional(readOnly = true)
    public CustomerProfilePageResponse searchByTag(String tag, int page, int size) {
        String normalizedTag = ServiceSupport.normalizeRequiredText(tag, "tag");
        Pageable pageable = ServiceSupport.buildPageable(page, size);
        Page<CustomerProfile> result = customerProfileRepository.findDistinctByTag(normalizedTag, pageable);
        return CustomerProfilePageResponse.from(result);
    }

    private CustomerProfile findEntityById(Long id) {
        return customerProfileRepository.findById(id)
                .orElseThrow(() -> new CustomerProfileNotFoundException(id));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        Optional<CustomerProfile> existing = customerProfileRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent() && !existing.get().getId().equals(currentProfileId)) {
            throw new DuplicateCustomerProfileEmailException(
                    "A customer profile with email '" + email + "' already exists"
            );
        }
    }

    private CustomerProfile saveWithEmailConflictTranslation(CustomerProfile profile, String email) {
        try {
            return customerProfileRepository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateCustomerProfileEmailException(
                    "A customer profile with email '" + email + "' already exists",
                    ex
            );
        }
    }
}
