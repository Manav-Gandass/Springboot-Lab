package edu.sst.homerepairservicehub;

import edu.sst.homerepairservicehub.model.CustomerProfile;
import edu.sst.homerepairservicehub.model.RepairRequest;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class HomeRepairServiceHubApplicationTests {

    @Autowired
    private CustomerProfileRepository customerProfileRepository;

    @Autowired
    private RepairRequestRepository repairRequestRepository;

    @BeforeEach
    void setUp() {
        repairRequestRepository.deleteAll();
        customerProfileRepository.deleteAll();
    }

    @Test
    void contextLoadsAndPersistsProfileAndRepairRequest() {
        CustomerProfile profile = new CustomerProfile();
        profile.setCustomerName("Rahul Verma");
        profile.setEmail("rahul.verma@example.com");
        profile.setServiceAreaDescription("Indiranagar and Koramangala residential zone");
        profile.setTags(List.of("plumbing", "electrical"));
        CustomerProfile savedProfile = customerProfileRepository.save(profile);

        assertNotNull(savedProfile.getId());
        assertNotNull(savedProfile.getCreatedAt());
        assertTrue(customerProfileRepository.findByEmailIgnoreCase("RAHUL.VERMA@EXAMPLE.COM").isPresent());

        RepairRequest request = new RepairRequest();
        request.setTitle("Kitchen sink pipe leak");
        request.setDescription("Water leaking steadily under the kitchen sink trap.");
        request.setTags(List.of("plumbing"));
        request.setOwner(savedProfile);
        RepairRequest savedRequest = repairRequestRepository.save(request);

        assertNotNull(savedRequest.getId());
        assertEquals(
                1,
                repairRequestRepository
                        .findByOwner_Id(savedProfile.getId(), PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "id")))
                        .getTotalElements()
        );
    }

    @Test
    void duplicateEmailConstraintIsEnforced() {
        CustomerProfile first = new CustomerProfile();
        first.setCustomerName("Neha Kapoor");
        first.setEmail("neha@example.com");
        first.setServiceAreaDescription("HSR Layout Sector 2");
        customerProfileRepository.saveAndFlush(first);

        CustomerProfile duplicate = new CustomerProfile();
        duplicate.setCustomerName("Neha K");
        duplicate.setEmail("neha@example.com");
        duplicate.setServiceAreaDescription("BTM Layout");

        assertThrows(DataIntegrityViolationException.class,
                () -> customerProfileRepository.saveAndFlush(duplicate));
    }
}
