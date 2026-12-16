package io.mailtrap.model.response.contactsegments;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * A contact segment with its contact counts, as a get by ID returns it.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ContactSegmentWithStats extends ContactSegment {

    private ContactSegmentStats stats;

}
