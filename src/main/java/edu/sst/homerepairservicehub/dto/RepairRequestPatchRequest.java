package edu.sst.homerepairservicehub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@ValidPatchFields
public class RepairRequestPatchRequest implements ExplicitNullCheckable {

    @Size(min = 2, max = 100, message = "title must be between 2 and 100 characters")
    private String title;

    @Size(min = 5, max = 1000, message = "description must be between 5 and 1000 characters")
    private String description;

    @Size(max = 10, message = "tags must contain at most 10 items")
    private List<
            @NotBlank(message = "each tag must not be blank")
            @Size(min = 1, max = 40, message = "each tag must be between 1 and 40 characters")
            String> tags;

    @Positive(message = "ownerId must be a positive integer")
    private Long ownerId;

    private boolean titlePresent;
    private boolean descriptionPresent;
    private boolean tagsPresent;
    private boolean ownerIdPresent;

    public RepairRequestPatchRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.titlePresent = true;
        this.title = DtoNormalization.trimIfNotNull(title);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.descriptionPresent = true;
        this.description = DtoNormalization.trimIfNotNull(description);
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tagsPresent = true;
        this.tags = DtoNormalization.trimTagsIfNotNull(tags);
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerIdPresent = true;
        this.ownerId = ownerId;
    }

    @Override
    public List<String> explicitNullFields() {
        List<String> fields = new ArrayList<>();
        if (titlePresent && title == null) {
            fields.add("title");
        }
        if (descriptionPresent && description == null) {
            fields.add("description");
        }
        if (tagsPresent && tags == null) {
            fields.add("tags");
        }
        if (ownerIdPresent && ownerId == null) {
            fields.add("ownerId");
        }
        return fields;
    }
}
