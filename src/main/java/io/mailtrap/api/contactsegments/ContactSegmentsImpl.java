package io.mailtrap.api.contactsegments;

import io.mailtrap.Constants;
import io.mailtrap.api.apiresource.ApiResource;
import io.mailtrap.config.MailtrapConfig;
import io.mailtrap.http.RequestData;
import io.mailtrap.model.request.contactsegments.CreateContactSegmentRequest;
import io.mailtrap.model.request.contactsegments.UpdateContactSegmentRequest;
import io.mailtrap.model.response.contactsegments.ContactSegmentListResponse;
import io.mailtrap.model.response.contactsegments.ContactSegmentResponse;
import io.mailtrap.model.response.contactsegments.ContactSegmentWithStatsResponse;

import java.util.Optional;

import static io.mailtrap.http.RequestData.entry;

public class ContactSegmentsImpl extends ApiResource implements ContactSegments {

    public ContactSegmentsImpl(final MailtrapConfig config) {
        super(config);
        this.apiHost = Constants.GENERAL_HOST;
    }

    @Override
    public ContactSegmentListResponse getContactSegments(final long accountId, final ContactSegmentListFilter filter) {
        final var queryParams = RequestData.buildQueryParams(
            entry("per_page", Optional.ofNullable(filter).map(ContactSegmentListFilter::getPerPage)),
            entry("token", Optional.ofNullable(filter).map(ContactSegmentListFilter::getToken))
        );

        return httpClient.get(
            String.format(apiHost + "/api/accounts/%d/contacts/segments", accountId),
            new RequestData(queryParams),
            ContactSegmentListResponse.class
        );
    }

    @Override
    public ContactSegmentResponse createContactSegment(final long accountId, final CreateContactSegmentRequest request) {
        return httpClient.post(
            String.format(apiHost + "/api/accounts/%d/contacts/segments", accountId),
            request,
            new RequestData(),
            ContactSegmentResponse.class
        );
    }

    @Override
    public ContactSegmentWithStatsResponse getContactSegment(final long accountId, final long segmentId) {
        return httpClient.get(
            String.format(apiHost + "/api/accounts/%d/contacts/segments/%d", accountId, segmentId),
            new RequestData(),
            ContactSegmentWithStatsResponse.class
        );
    }

    @Override
    public ContactSegmentResponse updateContactSegment(final long accountId, final long segmentId,
                                                       final UpdateContactSegmentRequest request) {
        return httpClient.patch(
            String.format(apiHost + "/api/accounts/%d/contacts/segments/%d", accountId, segmentId),
            request,
            new RequestData(),
            ContactSegmentResponse.class
        );
    }

    @Override
    public void deleteContactSegment(final long accountId, final long segmentId) {
        httpClient.delete(
            String.format(apiHost + "/api/accounts/%d/contacts/segments/%d", accountId, segmentId),
            new RequestData(),
            Void.class
        );
    }
}
