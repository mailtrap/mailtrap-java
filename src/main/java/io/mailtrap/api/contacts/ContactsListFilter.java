package io.mailtrap.api.contacts;

import io.mailtrap.model.response.contacts.ContactStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Filtering and pagination parameters for listing contacts. All fields are optional;
 * {@code null} fields are omitted from the query string. A contact must match every filter
 * that is set.
 */
@Data
@NoArgsConstructor
// Private: new fields go through the builder, so the public constructors keep their signatures
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class ContactsListFilter {

    /**
     * Only contacts in this contact list.
     */
    private Long listId;

    /**
     * Only contacts that match this contact segment, unsubscribed ones included.
     */
    private Long segmentId;

    /**
     * Only contacts with this status. Deleted contacts are left out unless it is
     * {@link ContactStatus#DELETED}.
     */
    private ContactStatus status;

    /**
     * Only contacts whose email contains this value (case-insensitive).
     */
    private String email;

    /**
     * Number of contacts per page (max 50, default 25).
     */
    private Integer perPage;

    /**
     * Cursor from the previous response's {@code pagination.nextToken}. Leave it out for the
     * first page.
     */
    private String token;
}
