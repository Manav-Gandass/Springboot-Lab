package edu.sst.homerepairservicehub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@ValidPatchFields
public class CustomerProfilePatchRequest implements ExplicitNullCheckable {

    @Size(min = 2, max = 100, message = "customerName must be between 2 and 100 characters")
    private String customerName;

    @Email(message = "email must be a valid email address")
    @Size(min = 1, max = 254, message = "email must be between 1 and 254 characters")
    private String email;

    @Size(min = 5, max = 1000, message = "serviceAreaDescription must be between 5 and 1000 characters")
    private String serviceAreaDescription;

    @Size(max = 10, message = "tags must contain at most 10 items")
    private List<
            @NotBlank(message = "each tag must not be blank")
            @Size(min = 1, max = 40, message = "each tag must be between 1 and 40 characters")
            String> tags;

    private boolean customerNamePresent;
    private boolean emailPresent;
    private boolean serviceAreaDescriptionPresent;
    private boolean tagsPresent;

    public CustomerProfilePatchRequest() {
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerNamePresent = true;
        this.customerName = DtoNormalization.trimIfNotNull(customerName);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.emailPresent = true;
        this.email = DtoNormalization.trimIfNotNull(email);
    }

    public String getServiceAreaDescription() {
        return serviceAreaDescription;
    }

    public void setServiceAreaDescription(String serviceAreaDescription) {
        this.serviceAreaDescriptionPresent = true;
        this.serviceAreaDescription = DtoNormalization.trimIfNotNull(serviceAreaDescription);
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tagsPresent = true;
        this.tags = DtoNormalization.trimTagsIfNotNull(tags);
    }

    @Override
    public List<String> explicitNullFields() {
        List<String> fields = new ArrayList<>();
        if (customerNamePresent && customerName == null) {
            fields.add("customerName");
        }
        if (emailPresent && email == null) {
            fields.add("email");
        }
        if (serviceAreaDescriptionPresent && serviceAreaDescription == null) {
            fields.add("serviceAreaDescription");
        }
        if (tagsPresent && tags == null) {
            fields.add("tags");
        }
        return fields;
    }
}
