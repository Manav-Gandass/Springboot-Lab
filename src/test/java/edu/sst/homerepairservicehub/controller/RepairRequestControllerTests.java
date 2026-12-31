package edu.sst.homerepairservicehub.controller;

import edu.sst.homerepairservicehub.model.CustomerProfile;
import edu.sst.homerepairservicehub.model.RepairRequest;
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
class RepairRequestControllerTests {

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
    void createAndRetrieveListing() throws Exception {
        CustomerProfile owner = saveProfile("Arjun Das", "arjun@example.com", "BTM Layout Stage 2");

        String body = """
                {
                  "title": "  Bathroom tap replacement  ",
                  "description": "Washbasin mixer tap is dripping continuously and needs replacement.",
                  "tags": ["plumbing", "bathroom"],
                  "ownerId": %d
                }
                """.formatted(owner.getId());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Bathroom tap replacement"))
                .andExpect(jsonPath("$.ownerId").value(owner.getId()))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("plumbing", "bathroom")));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("Bathroom tap replacement"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void createRejectsInvalidFieldsAndNegativeOwnerId() throws Exception {
        CustomerProfile owner = saveProfile("Neha Rao", "neha@example.com", "Jayanagar 4th block");

        String invalidOwnerId = """
                {
                  "title": "Leaking pipe",
                  "description": "Kitchen sink pipe drips steadily.",
                  "tags": ["plumbing"],
                  "ownerId": 0
                }
                """;
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidOwnerId))
                .andExpect(status().isBadRequest());

        String missingTags = """
                {
                  "title": "Leaking pipe",
                  "description": "Kitchen sink pipe drips steadily.",
                  "ownerId": %d
                }
                """.formatted(owner.getId());
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(missingTags))
                .andExpect(status().isBadRequest());

        String tooLongTag = """
                {
                  "title": "Leaking pipe",
                  "description": "Kitchen sink pipe drips steadily.",
                  "tags": ["%s"],
                  "ownerId": %d
                }
                """.formatted("a".repeat(41), owner.getId());
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tooLongTag))
                .andExpect(status().isBadRequest());

        assertThat(repairRequestRepository.count()).isZero();
    }

    @Test
    void createWithMissingOwnerReturnsNotFound() throws Exception {
        String body = """
                {
                  "title": "Ceiling fan wiring",
                  "description": "Living room ceiling fan regulator needs rewiring.",
                  "tags": ["electrical"],
                  "ownerId": 999999
                }
                """;

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByIdReplaceAndPatchListingWithValidation() throws Exception {
        CustomerProfile owner1 = saveProfile("Owner One", "owner1@example.com", "Bellandur Gate");
        CustomerProfile owner2 = saveProfile("Owner Two", "owner2@example.com", "Sarjapur Road");
        RepairRequest saved = saveListing(
                "Main door lock jam",
                "Mortise lock cylinder sticks when turning from outside.",
                List.of("carpentry", "hardware"),
                owner1
        );

        mockMvc.perform(get("/api/listings/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.ownerId").value(owner1.getId()));

        mockMvc.perform(get("/api/listings/{id}", -5))
                .andExpect(status().isBadRequest());

        String replaceBody = """
                {
                  "title": "Main door latch alignment",
                  "description": "Door strike plate misaligned causing latch to jam.",
                  "tags": ["carpentry"],
                  "ownerId": %d
                }
                """.formatted(owner2.getId());

        mockMvc.perform(put("/api/listings/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(replaceBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Main door latch alignment"))
                .andExpect(jsonPath("$.ownerId").value(owner2.getId()))
                .andExpect(jsonPath("$.tags", hasSize(1)))
                .andExpect(jsonPath("$.tags[0]").value("carpentry"));

        mockMvc.perform(patch("/api/listings/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Main door latch alignment"))
                .andExpect(jsonPath("$.tags", hasSize(1)));

        mockMvc.perform(patch("/api/listings/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerId\": null}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/listings/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"x\"}"))
                .andExpect(status().isBadRequest());

        String patchBody = """
                {
                  "description": "Updated description after checking frame hinge.",
                  "tags": []
                }
                """;

        mockMvc.perform(patch("/api/listings/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Main door latch alignment"))
                .andExpect(jsonPath("$.description").value("Updated description after checking frame hinge."))
                .andExpect(jsonPath("$.ownerId").value(owner2.getId()))
                .andExpect(jsonPath("$.tags", hasSize(0)));
    }

    @Test
    void searchByTagAndFindByOwnerIdSupportPaginationAndDistinctCount() throws Exception {
        CustomerProfile owner1 = saveProfile("Priya Sharma", "priya@example.com", "Hebbal Ring Road");
        CustomerProfile owner2 = saveProfile("Dev Patel", "dev@example.com", "Yelahanka New Town");
        CustomerProfile owner3 = saveProfile("Sonal Kapoor", "sonal@example.com", "RT Nagar");

        saveListing("Sink drain block", "Kitchen sink drains slowly.", List.of("plumbing", "PLUMBING"), owner1);
        saveListing("MCB tripping", "Main breaker trips when geyser turns on.", List.of("electrical"), owner1);
        saveListing("Overhead tank float valve", "Valve does not shut off water supply.", List.of("PLUMBING"), owner2);
        saveListing("Bathroom shower mixer", "Mixer handle leaks around spindle.", List.of("plumbing"), owner1);

        mockMvc.perform(get("/api/listings/search").param("tag", "plumbing").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].title").value("Sink drain block"))
                .andExpect(jsonPath("$.content[1].title").value("Overhead tank float valve"))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", owner1.getId()).param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("Bathroom shower mixer"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(false))
                .andExpect(jsonPath("$.last").value(true));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", owner3.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 999999L))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 0))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/listings/search").param("tag", ""))
                .andExpect(status().isBadRequest());
    }

    private CustomerProfile saveProfile(String name, String email, String area) {
        CustomerProfile profile = new CustomerProfile();
        profile.setCustomerName(name);
        profile.setEmail(email);
        profile.setServiceAreaDescription(area);
        profile.setTags(List.of());
        return customerProfileRepository.saveAndFlush(profile);
    }

    private RepairRequest saveListing(String title, String description, List<String> tags, CustomerProfile owner) {
        RepairRequest request = new RepairRequest();
        request.setTitle(title);
        request.setDescription(description);
        request.setTags(tags);
        request.setOwner(owner);
        return repairRequestRepository.saveAndFlush(request);
    }
}
