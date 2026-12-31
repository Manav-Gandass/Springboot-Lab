package edu.sst.homerepairservicehub.dto;

import edu.sst.homerepairservicehub.model.CustomerProfile;
import org.springframework.data.domain.Page;

import java.util.List;

public class CustomerProfilePageResponse extends BasePageResponse<CustomerProfileResponse> {

    public CustomerProfilePageResponse() {
    }

    public CustomerProfilePageResponse(
            List<CustomerProfileResponse> content,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean first,
            boolean last) {
        super(content, page, size, totalElements, totalPages, first, last);
    }

    public static CustomerProfilePageResponse from(Page<CustomerProfile> pageResult) {
        return mapPage(pageResult, CustomerProfileResponse::from, CustomerProfilePageResponse::new);
    }
}
