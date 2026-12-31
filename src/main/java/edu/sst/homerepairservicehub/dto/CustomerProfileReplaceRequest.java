package edu.sst.homerepairservicehub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class CustomerProfileReplaceRequest {

    @NotBlank(message = "customerName is required")
    @Size(min = 2, max = 100, message = "customerName must be between 2 and 100 characters")
    private String customerName;

    @NotBlank(message = "email is required")
    @Email(message = "email must be a valid email address")
    @Size(max = 254, message = "email must be at most 254 characters")
    private String email;

    @NotBlank(message = "serviceAreaDescription is required")
    @Size(min = 5, max = 1000, message = "serviceAreaDescription must be between 5 and 1000 characters")
    private String serviceAreaDescription;

    @NotNull(message = "tags is required")
    @Size(max = 10, message = "tags must contain at most 10 items")
    private List<
            @NotBlank(message = "each tag must not be blank")
            @Size(min = 1, max = 40, message = "each tag must be between 1 and 40 characters")
            String> tags;

    public CustomerProfileReplaceRequest() {
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = DtoNormalization.trimIfNotNull(customerName);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = DtoNormalization.trimIfNotNull(email);
    }

    public String getServiceAreaDescription() {
        return serviceAreaDescription;
    }

    public void setServiceAreaDescription(String serviceAreaDescription) {
        this.serviceAreaDescription = DtoNormalization.trimIfNotNull(serviceAreaDescription);
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = DtoNormalization.trimTagsIfNotNull(tags);
    }
}
