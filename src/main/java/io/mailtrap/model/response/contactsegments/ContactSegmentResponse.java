package io.mailtrap.model.response.contactsegments;

import lombok.Data;

/**
 * A single contact segment, wrapped as {@code data}.
 */
@Data
public class ContactSegmentResponse {

    private ContactSegment data;

}
