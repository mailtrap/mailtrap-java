package io.mailtrap.api.contacts;

import io.mailtrap.Constants;
import io.mailtrap.api.apiresource.ApiResource;
import io.mailtrap.config.MailtrapConfig;
import io.mailtrap.http.RequestData;
import io.mailtrap.model.request.contacts.CreateContactRequest;
import io.mailtrap.model.request.contacts.UpdateContactRequest;
import io.mailtrap.model.response.contacts.ContactStatus;
import io.mailtrap.model.response.contacts.ContactsListResponse;
import io.mailtrap.model.response.contacts.CreateContactResponse;
import io.mailtrap.model.response.contacts.GetContactResponse;
import io.mailtrap.model.response.contacts.UpdateContactResponse;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static io.mailtrap.http.RequestData.entry;

public class ContactsImpl extends ApiResource implements Contacts {

    public ContactsImpl(final MailtrapConfig config) {
        super(config);
        this.apiHost = Constants.GENERAL_HOST;
    }

    @Override
    public ContactsListResponse getContacts(final long accountId, final ContactsListFilter filter) {
        final var queryParams = RequestData.buildQueryParams(
            entry("list_id", Optional.ofNullable(filter).map(ContactsListFilter::getListId)),
            entry("segment_id", Optional.ofNullable(filter).map(ContactsListFilter::getSegmentId)),
            entry("status", Optional.ofNullable(filter).map(ContactsListFilter::getStatus).map(ContactStatus::getValue)),
            entry("email", Optional.ofNullable(filter).map(ContactsListFilter::getEmail)),
            entry("per_page", Optional.ofNullable(filter).map(ContactsListFilter::getPerPage)),
            entry("token", Optional.ofNullable(filter).map(ContactsListFilter::getToken))
        );

        return httpClient.get(
            String.format(apiHost + "/api/accounts/%d/contacts", accountId),
            new RequestData(queryParams),
            ContactsListResponse.class
        );
    }

    @Override
    public CreateContactResponse createContact(final long accountId, final CreateContactRequest request) {
        return httpClient.post(
            String.format(apiHost + "/api/accounts/%d/contacts", accountId),
            request,
            new RequestData(),
            CreateContactResponse.class
        );
    }

    @Override
    public GetContactResponse getContact(final long accountId, final String idOrEmail) {
        return httpClient.get(
            String.format(apiHost + "/api/accounts/%d/contacts/%s", accountId,
                URLEncoder.encode(idOrEmail, StandardCharsets.UTF_8)),
            new RequestData(),
            GetContactResponse.class
        );
    }

    @Override
    public void deleteContact(final long accountId, final String idOrEmail) {
        httpClient.delete(
            String.format(apiHost + "/api/accounts/%d/contacts/%s", accountId,
                URLEncoder.encode(idOrEmail, StandardCharsets.UTF_8)),
            new RequestData(),
            Void.class
        );
    }

    @Override
    public UpdateContactResponse updateContact(final long accountId, final String idOrEmail, final UpdateContactRequest request) {
        return httpClient.patch(
            String.format(apiHost + "/api/accounts/%d/contacts/%s", accountId,
                URLEncoder.encode(idOrEmail, StandardCharsets.UTF_8)),
            request,
            new RequestData(),
            UpdateContactResponse.class
        );
    }
}
