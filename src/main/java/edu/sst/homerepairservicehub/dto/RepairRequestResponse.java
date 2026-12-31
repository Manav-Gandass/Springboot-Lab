package edu.sst.homerepairservicehub.dto;

import edu.sst.homerepairservicehub.model.RepairRequest;

import java.time.LocalDateTime;
import java.util.List;

public class RepairRequestResponse {

    private Long id;
    private String title;
    private String description;
    private List<String> tags;
    private Long ownerId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public RepairRequestResponse() {
    }

    public RepairRequestResponse(
            Long id,
            String title,
            String description,
            List<String> tags,
            Long ownerId,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.tags = tags;
        this.ownerId = ownerId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static RepairRequestResponse from(RepairRequest request) {
        return new RepairRequestResponse(
                request.getId(),
                request.getTitle(),
                request.getDescription(),
                List.copyOf(request.getTags()),
                request.getOwner().getId(),
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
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
