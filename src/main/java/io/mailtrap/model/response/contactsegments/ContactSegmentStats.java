package io.mailtrap.model.response.contactsegments;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Contact counts of a contact segment, worked out when the segment is requested. Both are
 * {@code 0} for a segment without conditions.
 */
@Data
public class ContactSegmentStats {

    /**
     * Contacts that match the conditions, unsubscribed ones included.
     */
    @JsonProperty("contacts_count")
    private Integer contactsCount;

    /**
     * Subscribed contacts that match the conditions.
     */
    @JsonProperty("subscribed_contacts_count")
    private Integer subscribedContactsCount;

}
