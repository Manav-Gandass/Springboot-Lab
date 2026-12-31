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
                  "title": "Bathroom tap replacement",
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
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Bathroom tap replacement"));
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
    void findByIdAndReplaceAndPatchListing() throws Exception {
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
    void searchByTagAndFindByOwnerId() throws Exception {
        CustomerProfile owner1 = saveProfile("Priya Sharma", "priya@example.com", "Hebbal Ring Road");
        CustomerProfile owner2 = saveProfile("Dev Patel", "dev@example.com", "Yelahanka New Town");

        saveListing("Sink drain block", "Kitchen sink drains slowly.", List.of("plumbing"), owner1);
        saveListing("MCB tripping", "Main breaker trips when geyser turns on.", List.of("electrical"), owner1);
        saveListing("Overhead tank float valve", "Valve does not shut off water supply.", List.of("PLUMBING"), owner2);

        mockMvc.perform(get("/api/listings/search").param("tag", "plumbing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Sink drain block"))
                .andExpect(jsonPath("$[1].title").value("Overhead tank float valve"));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", owner1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].ownerId").value(owner1.getId()))
                .andExpect(jsonPath("$[1].ownerId").value(owner1.getId()));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 999999L))
                .andExpect(status().isNotFound());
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
