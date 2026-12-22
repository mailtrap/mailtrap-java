package io.mailtrap.api.contactsegments;

import io.mailtrap.model.request.contactsegments.CreateContactSegmentRequest;
import io.mailtrap.model.request.contactsegments.UpdateContactSegmentRequest;
import io.mailtrap.model.response.contactsegments.ContactSegmentListResponse;
import io.mailtrap.model.response.contactsegments.ContactSegmentResponse;
import io.mailtrap.model.response.contactsegments.ContactSegmentWithStatsResponse;

/**
 * Contact Segments API. A segment picks contacts by conditions; see the Contact Segments
 * section of the API docs for the fields, operators and values a condition takes.
 */
public interface ContactSegments {

    /**
     * List the account's contact segments, oldest first. Each segment comes with its conditions
     * but without contact counts: get a single segment for those.
     *
     * @param accountId unique account ID
     * @param filter    pagination parameters; {@code null} for the first page with API defaults
     * @return a page of segments and the pagination metadata; pass
     * {@code getPagination().getNextToken()} with the same {@code perPage} to get the next page
     */
    ContactSegmentListResponse getContactSegments(long accountId, ContactSegmentListFilter filter);

    /**
     * Create a contact segment.
     *
     * @param accountId unique account ID
     * @param request   the segment name and, optionally, its conditions
     * @return the created segment
     * @throws io.mailtrap.exception.http.HttpClientException of status {@code 422} when the name
     *         or the conditions are invalid; its message says what is wrong
     */
    ContactSegmentResponse createContactSegment(long accountId, CreateContactSegmentRequest request);

    /**
     * Get a contact segment by ID, with its contact counts.
     *
     * @param accountId unique account ID
     * @param segmentId unique contact segment ID
     * @return the segment and its {@code stats}
     */
    ContactSegmentWithStatsResponse getContactSegment(long accountId, long segmentId);

    /**
     * Update a contact segment. Only the fields set in the request are changed.
     *
     * @param accountId unique account ID
     * @param segmentId unique contact segment ID
     * @param request   the new name, the new conditions, or both
     * @return the updated segment
     * @throws io.mailtrap.exception.http.HttpClientException of status {@code 422} when the name
     *         or the conditions are invalid; its message says what is wrong
     */
    ContactSegmentResponse updateContactSegment(long accountId, long segmentId, UpdateContactSegmentRequest request);

    /**
     * Delete a contact segment. It is also removed from the audience of draft campaigns.
     *
     * @param accountId unique account ID
     * @param segmentId unique contact segment ID
     * @throws io.mailtrap.exception.http.HttpClientException of status {@code 422} while a
     *         campaign that uses the segment is scheduled, under review, queued or sending
     */
    void deleteContactSegment(long accountId, long segmentId);
}
