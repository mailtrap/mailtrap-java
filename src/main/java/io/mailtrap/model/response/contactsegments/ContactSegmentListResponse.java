package io.mailtrap.model.response.contactsegments;

import io.mailtrap.model.response.Pagination;
import lombok.Data;

import java.util.List;

/**
 * Paginated list of contact segments, wrapped as {@code data} alongside page-token pagination
 * metadata.
 */
@Data
public class ContactSegmentListResponse {

    private List<ContactSegment> data;

    private Pagination pagination;

}
