package edu.sst.homerepairservicehub.exception;

import edu.sst.homerepairservicehub.dto.ErrorResponse;
import edu.sst.homerepairservicehub.model.CustomerProfile;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(GlobalExceptionHandlerTests.TestFailureController.class)
class GlobalExceptionHandlerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerProfileRepository customerProfileRepository;

    @Autowired
    private RepairRequestRepository repairRequestRepository;

    @Autowired
    private GlobalExceptionHandler globalExceptionHandler;

    @BeforeEach
    void setUp() {
        repairRequestRepository.deleteAll();
        customerProfileRepository.deleteAll();
    }

    @Test
    void profileAndListingNotFoundReturnStandardErrorResponse() throws Exception {
        mockMvc.perform(get("/api/profiles/{id}", 40404L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message", containsString("40404")))
                .andExpect(jsonPath("$.path").value("/api/profiles/40404"))
                .andExpect(jsonPath("$.errors").isMap())
                .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(get("/api/listings/{id}", 50505L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message", containsString("50505")))
                .andExpect(jsonPath("$.path").value("/api/listings/50505"))
                .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 60606L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message", containsString("60606")))
                .andExpect(jsonPath("$.path").value("/api/listings/by-owner/60606"))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    void duplicateEmailReturnsConflictAndLeavesStoredProfileUnchanged() throws Exception {
        CustomerProfile existing = new CustomerProfile();
        existing.setCustomerName("Asha Menon");
        existing.setEmail("asha@example.com");
        existing.setServiceAreaDescription("Indiranagar 12th Main");
        existing.setTags(List.of("plumbing"));
        customerProfileRepository.saveAndFlush(existing);

        String duplicateBody = """
                {
                  "customerName": "Asha Duplicate",
                  "email": "ASHA@example.com",
                  "serviceAreaDescription": "Koramangala 3rd Block",
                  "tags": ["electrical"]
                }
                """;

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message", containsString("already exists")))
                .andExpect(jsonPath("$.path").value("/api/profiles"))
                .andExpect(jsonPath("$.errors").isEmpty());

        assertThat(customerProfileRepository.count()).isEqualTo(1);
        assertThat(customerProfileRepository.findById(existing.getId()).orElseThrow().getCustomerName())
                .isEqualTo("Asha Menon");
    }

    @Test
    void bodyValidationReturnsFieldDetails() throws Exception {
        String invalidBody = """
                {
                  "customerName": "A",
                  "email": "bad-email",
                  "serviceAreaDescription": "no"
                }
                """;

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/api/profiles"))
                .andExpect(jsonPath("$.errors.customerName").isString())
                .andExpect(jsonPath("$.errors.email").isString())
                .andExpect(jsonPath("$.errors.serviceAreaDescription").isString())
                .andExpect(jsonPath("$.errors.tags").isString());

        CustomerProfile saved = new CustomerProfile();
        saved.setCustomerName("Deepak Rao");
        saved.setEmail("deepak@example.com");
        saved.setServiceAreaDescription("Ulsoor Lake Road");
        saved.setTags(List.of("plumbing"));
        saved = customerProfileRepository.saveAndFlush(saved);

        mockMvc.perform(patch("/api/profiles/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/profiles/" + saved.getId()))
                .andExpect(jsonPath("$.errors.email").isString());
    }

    @Test
    void parameterValidationReturnsBadRequestWithErrorsMap() throws Exception {
        mockMvc.perform(get("/api/profiles/{id}", 0))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/profiles/0"))
                .andExpect(jsonPath("$.errors.id").isString());

        mockMvc.perform(get("/api/listings").param("page", "-1").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/listings"))
                .andExpect(jsonPath("$.errors.page").isString())
                .andExpect(jsonPath("$.errors.size").isString());

        mockMvc.perform(get("/api/listings/search").param("tag", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/listings/search"))
                .andExpect(jsonPath("$.errors.tag").isString());
    }

    @Test
    void malformedJsonWrongTypeAndMissingParamReturnBadRequest() throws Exception {
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\": \"Broken"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Malformed JSON request body"))
                .andExpect(jsonPath("$.path").value("/api/profiles"))
                .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(get("/api/profiles/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/profiles/not-a-number"))
                .andExpect(jsonPath("$.errors.id").isString());

        mockMvc.perform(get("/api/profiles").param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/profiles"))
                .andExpect(jsonPath("$.errors.page").isString());

        mockMvc.perform(get("/api/profiles/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/profiles/search"))
                .andExpect(jsonPath("$.errors.tag").isString());

        mockMvc.perform(get("/api/listings/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/listings/search"))
                .andExpect(jsonPath("$.errors.tag").isString());
    }

    @Test
    void frameworkHttpErrorsPreserveStatusCodes() throws Exception {
        mockMvc.perform(delete("/api/profiles"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.path").value("/api/profiles"))
                .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("plain text body"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(jsonPath("$.path").value("/api/profiles"))
                .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(get("/api/unknown-endpoint"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/unknown-endpoint"))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    void simulatedUnexpectedExceptionReturnsSafe500Response() throws Exception {
        mockMvc.perform(get("/api/test-errors/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Internal server error"))
                .andExpect(jsonPath("$.message", not(containsString("secret"))))
                .andExpect(jsonPath("$.path").value("/api/test-errors/unexpected"))
                .andExpect(jsonPath("$.errors").isMap())
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    void invalidRequestExceptionReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/test-errors/invalid-request"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid service input"))
                .andExpect(jsonPath("$.path").value("/api/test-errors/invalid-request"))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    void handleParameterValidationSupportsConstraintViolationException() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/profiles/search");
        ConstraintViolationException ex = new ConstraintViolationException("Invalid parameter", Set.of());

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleParameterValidation(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(400);
        assertThat(response.getBody().getPath()).isEqualTo("/api/profiles/search");
        assertThat(response.getBody().getErrors()).isEmpty();
    }

    @TestConfiguration
    static class TestFailureController {

        @RestController
        @RequestMapping("/api/test-errors")
        static class FailingEndpoints {

            @GetMapping("/unexpected")
            public String unexpected() {
                throw new IllegalStateException("secret internal failure detail");
            }

            @GetMapping("/invalid-request")
            public String invalidRequest() {
                throw new InvalidRequestException("Invalid service input");
            }
        }
    }
}
