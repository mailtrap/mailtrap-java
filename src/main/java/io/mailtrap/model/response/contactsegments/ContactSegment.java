package io.mailtrap.model.response.contactsegments;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.mailtrap.model.request.contactsegments.ContactSegmentCondition;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * A contact segment: a named set of conditions that picks the account's contacts.
 */
@Data
public class ContactSegment {

    private Long id;

    private String name;

    /**
     * Groups of conditions: a contact matches when it matches every condition of at least one
     * group. Empty when the segment has no conditions.
     */
    private List<List<ContactSegmentCondition>> conditions;

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;

    @JsonProperty("updated_at")
    private OffsetDateTime updatedAt;

}
