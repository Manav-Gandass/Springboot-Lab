package edu.sst.homerepairservicehub.controller;

import edu.sst.homerepairservicehub.model.CustomerProfile;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerProfileControllerTests {

    @Autowired
    private MockMvc mockMvc;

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
    void createAndRetrieveProfile() throws Exception {
        String body = """
                {
                  "customerName": "  Ananya Rao  ",
                  "email": "ananya@example.com",
                  "serviceAreaDescription": "Jayanagar and JP Nagar residential blocks",
                  "tags": ["plumbing", "electrical"]
                }
                """;

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.customerName").value("Ananya Rao"))
                .andExpect(jsonPath("$.email").value("ananya@example.com"))
                .andExpect(jsonPath("$.serviceAreaDescription").value("Jayanagar and JP Nagar residential blocks"))
                .andExpect(jsonPath("$.tags", hasSize(2)))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("plumbing", "electrical")));

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email").value("ananya@example.com"));
    }

    @Test
    void createWithDuplicateEmailReturnsConflict() throws Exception {
        saveProfile("Rohan Mehta", "rohan@example.com", "Indiranagar 100ft road", List.of("carpentry"));

        String duplicateBody = """
                {
                  "customerName": "Rohan Duplicate",
                  "email": "ROHAN@example.com",
                  "serviceAreaDescription": "Koramangala 4th block",
                  "tags": ["painting"]
                }
                """;

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateBody))
                .andExpect(status().isConflict());
    }

    @Test
    void findByIdReturnsProfileOrNotFound() throws Exception {
        CustomerProfile saved = saveProfile(
                "Vikram Singh",
                "vikram@example.com",
                "Whitefield Main Road",
                List.of("appliance-repair")
        );

        mockMvc.perform(get("/api/profiles/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.customerName").value("Vikram Singh"));

        mockMvc.perform(get("/api/profiles/{id}", 999999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void replaceUpdatesAllFields() throws Exception {
        CustomerProfile saved = saveProfile(
                "Meera Nair",
                "meera@example.com",
                "Malleshwaram 8th cross",
                List.of("plumbing", "painting")
        );

        String replaceBody = """
                {
                  "customerName": "Meera Nair Updated",
                  "email": "meera.new@example.com",
                  "serviceAreaDescription": "Rajajinagar and Malleshwaram",
                  "tags": ["electrical"]
                }
                """;

        mockMvc.perform(put("/api/profiles/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(replaceBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Meera Nair Updated"))
                .andExpect(jsonPath("$.email").value("meera.new@example.com"))
                .andExpect(jsonPath("$.serviceAreaDescription").value("Rajajinagar and Malleshwaram"))
                .andExpect(jsonPath("$.tags", hasSize(1)))
                .andExpect(jsonPath("$.tags[0]").value("electrical"));
    }

    @Test
    void patchUpdatesOnlySuppliedFieldsAndAllowsClearingTags() throws Exception {
        CustomerProfile saved = saveProfile(
                "Kiran Joshi",
                "kiran@example.com",
                "Banashankari Stage 2",
                List.of("plumbing", "carpentry")
        );

        String patchBody = """
                {
                  "customerName": "Kiran K. Joshi",
                  "tags": []
                }
                """;

        mockMvc.perform(patch("/api/profiles/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Kiran K. Joshi"))
                .andExpect(jsonPath("$.email").value("kiran@example.com"))
                .andExpect(jsonPath("$.serviceAreaDescription").value("Banashankari Stage 2"))
                .andExpect(jsonPath("$.tags", hasSize(0)));
    }

    @Test
    void searchByTagReturnsMatchingDistinctProfiles() throws Exception {
        saveProfile("User One", "one@example.com", "HSR Sector 1", List.of("plumbing", "electrical"));
        saveProfile("User Two", "two@example.com", "HSR Sector 2", List.of("painting"));
        saveProfile("User Three", "three@example.com", "HSR Sector 3", List.of("PLUMBING"));

        mockMvc.perform(get("/api/profiles/search").param("tag", "plumbing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].email").value("one@example.com"))
                .andExpect(jsonPath("$[1].email").value("three@example.com"));
    }

    private CustomerProfile saveProfile(String name, String email, String area, List<String> tags) {
        CustomerProfile profile = new CustomerProfile();
        profile.setCustomerName(name);
        profile.setEmail(email);
        profile.setServiceAreaDescription(area);
        profile.setTags(tags);
        return customerProfileRepository.saveAndFlush(profile);
    }
}
