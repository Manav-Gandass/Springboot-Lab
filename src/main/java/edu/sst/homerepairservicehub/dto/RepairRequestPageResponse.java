package edu.sst.homerepairservicehub.dto;

import edu.sst.homerepairservicehub.model.RepairRequest;
import org.springframework.data.domain.Page;

import java.util.List;

public class RepairRequestPageResponse extends BasePageResponse<RepairRequestResponse> {

    public RepairRequestPageResponse() {
    }

    public RepairRequestPageResponse(
            List<RepairRequestResponse> content,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean first,
            boolean last) {
        super(content, page, size, totalElements, totalPages, first, last);
    }

    public static RepairRequestPageResponse from(Page<RepairRequest> pageResult) {
        return mapPage(pageResult, RepairRequestResponse::from, RepairRequestPageResponse::new);
    }
}
