package io.mailtrap.api.contacts;

import io.mailtrap.model.request.contacts.CreateContactRequest;
import io.mailtrap.model.request.contacts.UpdateContactRequest;
import io.mailtrap.model.response.contacts.ContactsListResponse;
import io.mailtrap.model.response.contacts.CreateContactResponse;
import io.mailtrap.model.response.contacts.GetContactResponse;
import io.mailtrap.model.response.contacts.UpdateContactResponse;

public interface Contacts {

    /**
     * List the account's contacts, a page at a time.
     *
     * @param accountId unique account ID
     * @param filter    filtering and pagination parameters; {@code null} for the first page of
     *                  all contacts
     * @return a page of contacts and the pagination metadata; pass
     * {@code getPagination().getNextToken()} as {@code token} with the same filters to get the
     * next page, until it is {@code null}
     */
    ContactsListResponse getContacts(long accountId, ContactsListFilter filter);

    /**
     * Create a new contact
     *
     * @param accountId unique account ID
     * @param request   required contact data
     * @return created contact
     * @throws io.mailtrap.exception.http.HttpServerException of status {@code 503} when the contact was saved but its
     *         subscription topic preferences were not: send them again in an update of the contact its message names
     */
    CreateContactResponse createContact(long accountId, CreateContactRequest request);

    /**
     * Get contact using id or email (URL encoded). A Deleted contact is returned too, with the status
     * {@link io.mailtrap.model.response.contacts.ContactStatus#DELETED}.
     *
     * @param accountId unique account ID
     * @param idOrEmail contact ID or Email
     * @return contact details
     */
    GetContactResponse getContact(long accountId, String idOrEmail);

    /**
     * Delete contact using id or email (URL encoded). A contact that had a campaign or automation email
     * delivered to it in the current billing cycle is kept as Deleted until the cycle ends, and still counts
     * toward the contacts limit. Any other contact is deleted permanently at once. To see which happened, call
     * {@link #getContact}: it returns the kept contact with the status
     * {@link io.mailtrap.model.response.contacts.ContactStatus#DELETED}.
     *
     * @param accountId unique account ID
     * @param idOrEmail contact ID or Email
     */
    void deleteContact(long accountId, String idOrEmail);

    /**
     * Update contact using id or email (URL encoded)
     *
     * @param accountId unique account ID
     * @param idOrEmail contact ID or Email
     * @param request   request body
     * @return updated contact
     * @throws io.mailtrap.exception.http.HttpServerException of status {@code 503} when the contact was saved but its
     *         subscription topic preferences were not: send them again in an update of the contact its message names
     */
    UpdateContactResponse updateContact(long accountId, String idOrEmail,
                                        UpdateContactRequest request);

}
