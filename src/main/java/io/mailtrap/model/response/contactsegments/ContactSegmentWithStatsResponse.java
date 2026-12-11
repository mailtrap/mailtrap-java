package io.mailtrap.model.response.contactsegments;

import lombok.Data;

/**
 * A single contact segment with its contact counts, wrapped as {@code data}.
 */
@Data
public class ContactSegmentWithStatsResponse {

    private ContactSegmentWithStats data;

}
