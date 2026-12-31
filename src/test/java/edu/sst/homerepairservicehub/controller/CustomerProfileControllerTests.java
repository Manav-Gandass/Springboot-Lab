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

import static org.assertj.core.api.Assertions.assertThat;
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
                  "tags": ["  plumbing ", "electrical"]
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
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].email").value("ananya@example.com"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void createRejectsInvalidFieldsWithoutPersisting() throws Exception {
        String tooShortAfterTrim = """
                {
                  "customerName": "  A  ",
                  "email": "valid@example.com",
                  "serviceAreaDescription": "Valid service area",
                  "tags": ["plumbing"]
                }
                """;
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tooShortAfterTrim))
                .andExpect(status().isBadRequest());

        String invalidEmailAndNullTag = """
                {
                  "customerName": "Valid Name",
                  "email": "not-an-email",
                  "serviceAreaDescription": "Valid service area",
                  "tags": [null]
                }
                """;
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidEmailAndNullTag))
                .andExpect(status().isBadRequest());

        String blankTag = """
                {
                  "customerName": "Valid Name",
                  "email": "valid@example.com",
                  "serviceAreaDescription": "Valid service area",
                  "tags": ["   "]
                }
                """;
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blankTag))
                .andExpect(status().isBadRequest());

        String tooManyTags = """
                {
                  "customerName": "Valid Name",
                  "email": "valid@example.com",
                  "serviceAreaDescription": "Valid service area",
                  "tags": ["t1","t2","t3","t4","t5","t6","t7","t8","t9","t10","t11"]
                }
                """;
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tooManyTags))
                .andExpect(status().isBadRequest());

        assertThat(customerProfileRepository.count()).isZero();
    }

    @Test
    void createAllowsMaxTrimmedNameBoundary() throws Exception {
        String maxName = "  " + "x".repeat(100) + "  ";
        String body = """
                {
                  "customerName": "%s",
                  "email": "max@example.com",
                  "serviceAreaDescription": "Koramangala 4th block",
                  "tags": []
                }
                """.formatted(maxName);

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerName").value("x".repeat(100)))
                .andExpect(jsonPath("$.tags", hasSize(0)));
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
    void findByIdReturnsProfileOrNotFoundOrBadRequest() throws Exception {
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

        mockMvc.perform(get("/api/profiles/{id}", 0))
                .andExpect(status().isBadRequest());
    }

    @Test
    void replaceUpdatesAllFieldsAndRejectsInvalidBody() throws Exception {
        CustomerProfile saved = saveProfile(
                "Meera Nair",
                "meera@example.com",
                "Malleshwaram 8th cross",
                List.of("plumbing", "painting")
        );

        String invalidReplaceBody = """
                {
                  "customerName": "Meera Nair Updated",
                  "email": "meera.new@example.com",
                  "serviceAreaDescription": "abc"
                }
                """;

        mockMvc.perform(put("/api/profiles/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidReplaceBody))
                .andExpect(status().isBadRequest());

        CustomerProfile unchanged = customerProfileRepository.findById(saved.getId()).orElseThrow();
        assertThat(unchanged.getEmail()).isEqualTo("meera@example.com");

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
    void patchSupportsEmptyNoOpPreservesOmittedAndRejectsExplicitNull() throws Exception {
        CustomerProfile saved = saveProfile(
                "Kiran Joshi",
                "kiran@example.com",
                "Banashankari Stage 2",
                List.of("plumbing", "carpentry")
        );

        mockMvc.perform(patch("/api/profiles/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Kiran Joshi"))
                .andExpect(jsonPath("$.email").value("kiran@example.com"))
                .andExpect(jsonPath("$.serviceAreaDescription").value("Banashankari Stage 2"))
                .andExpect(jsonPath("$.tags", hasSize(2)));

        mockMvc.perform(patch("/api/profiles/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\": null}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/profiles/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tags\": null}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/profiles/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"   \"}"))
                .andExpect(status().isBadRequest());

        CustomerProfile stillOriginal = customerProfileRepository.findById(saved.getId()).orElseThrow();
        assertThat(stillOriginal.getCustomerName()).isEqualTo("Kiran Joshi");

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
    void paginationAndTagSearchReturnOrderedPagesAndMetadata() throws Exception {
        saveProfile("User One", "one@example.com", "HSR Sector 1", List.of("plumbing", "PLUMBING"));
        saveProfile("User Two", "two@example.com", "HSR Sector 2", List.of("painting"));
        saveProfile("User Three", "three@example.com", "HSR Sector 3", List.of("PLUMBING"));
        saveProfile("User Four", "four@example.com", "HSR Sector 4", List.of("plumbing", "electrical"));

        mockMvc.perform(get("/api/profiles").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].email").value("one@example.com"))
                .andExpect(jsonPath("$.content[1].email").value("two@example.com"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(4))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));

        mockMvc.perform(get("/api/profiles").param("page", "5").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.page").value(5))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(4))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(false))
                .andExpect(jsonPath("$.last").value(true));

        mockMvc.perform(get("/api/profiles/search").param("tag", "plumbing").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].email").value("one@example.com"))
                .andExpect(jsonPath("$.content[1].email").value("three@example.com"))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));

        mockMvc.perform(get("/api/profiles/search").param("tag", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void invalidPagingOrSearchParametersReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/profiles").param("page", "-1"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles").param("size", "0"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles").param("size", "101"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/search").param("tag", "   "))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/search").param("tag", "a".repeat(41)))
                .andExpect(status().isBadRequest());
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
