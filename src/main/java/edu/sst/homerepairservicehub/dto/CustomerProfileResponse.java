package edu.sst.homerepairservicehub.dto;

import edu.sst.homerepairservicehub.model.CustomerProfile;

import java.time.LocalDateTime;
import java.util.List;

public class CustomerProfileResponse {

    private Long id;
    private String customerName;
    private String email;
    private String serviceAreaDescription;
    private List<String> tags;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public CustomerProfileResponse() {
    }

    public CustomerProfileResponse(
            Long id,
            String customerName,
            String email,
            String serviceAreaDescription,
            List<String> tags,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.id = id;
        this.customerName = customerName;
        this.email = email;
        this.serviceAreaDescription = serviceAreaDescription;
        this.tags = tags;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static CustomerProfileResponse from(CustomerProfile profile) {
        return new CustomerProfileResponse(
                profile.getId(),
                profile.getCustomerName(),
                profile.getEmail(),
                profile.getServiceAreaDescription(),
                List.copyOf(profile.getTags()),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getServiceAreaDescription() {
        return serviceAreaDescription;
    }

    public void setServiceAreaDescription(String serviceAreaDescription) {
        this.serviceAreaDescription = serviceAreaDescription;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
