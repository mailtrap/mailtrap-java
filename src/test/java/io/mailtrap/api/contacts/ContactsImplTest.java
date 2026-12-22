package io.mailtrap.api.contacts;

import io.mailtrap.Constants;
import io.mailtrap.config.MailtrapConfig;
import io.mailtrap.factory.MailtrapClientFactory;
import io.mailtrap.model.request.contacts.ContactSubscriptionTopic;
import io.mailtrap.model.request.contacts.CreateContact;
import io.mailtrap.model.request.contacts.CreateContactRequest;
import io.mailtrap.model.request.contacts.UpdateContact;
import io.mailtrap.model.request.contacts.UpdateContactRequest;
import io.mailtrap.model.response.contacts.ContactAction;
import io.mailtrap.model.response.contacts.ContactStatus;
import io.mailtrap.model.response.contacts.ContactsListResponse;
import io.mailtrap.model.response.contacts.CreateContactResponse;
import io.mailtrap.model.response.contacts.GetContactData;
import io.mailtrap.model.response.contacts.GetContactResponse;
import io.mailtrap.model.response.contacts.UpdateContactResponse;
import io.mailtrap.testutils.BaseTest;
import io.mailtrap.testutils.DataMock;
import io.mailtrap.testutils.TestHttpClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactsImplTest extends BaseTest {
    private final String topicsEmail = "topics@example.com";
    private final String topicsEmailEncoded = URLEncoder.encode(topicsEmail, StandardCharsets.UTF_8);
    private final String unreadableTopicsEmail = "unreadable-topics@example.com";
    private final String unreadableTopicsEmailEncoded = URLEncoder.encode(unreadableTopicsEmail, StandardCharsets.UTF_8);
    private final String deletedEmail = "deleted@example.com";
    private final String deletedEmailEncoded = URLEncoder.encode(deletedEmail, StandardCharsets.UTF_8);
    private final long segmentId = 12L;
    private final long listId = 3229L;
    private final String nextToken = "WzE3NDI4MjA2MDAyMzAsIjAxOGRkNWUzLWY2ZDItN2MwMC04ZjliLWU1YzNmMmQ4YTEzMiJd";

    private Contacts api;

    @BeforeEach
    public void init() {
        final TestHttpClient httpClient = new TestHttpClient(List.of(
                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts",
                        "GET", null, "api/contacts/listContactsResponse.json"),

                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts",
                        "GET", null, "api/contacts/listContactsBySegmentResponse.json",
                        Map.of("segment_id", segmentId, "status", "subscribed", "per_page", 1)),

                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts",
                        "GET", null, "api/contacts/listContactsLastPageResponse.json",
                        Map.of("list_id", listId, "email", "john@", "token", nextToken)),

                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts",
                        "GET", null, "api/contacts/listDeletedContactsResponse.json",
                        Map.of("status", "deleted")),

                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts",
                        "POST", "api/contacts/createContactRequest.json", "api/contacts/createContactResponse.json"),

                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts",
                        "POST", "api/contacts/createContactWithTopicsRequest.json", "api/contacts/createContactResponse.json"),

                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts/" + topicsEmailEncoded,
                        "GET", null, "api/contacts/getContactWithTopicsResponse.json"),

                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts/" + unreadableTopicsEmailEncoded,
                        "GET", null, "api/contacts/getContactUnreadableTopicsResponse.json"),

                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts/" + topicsEmailEncoded,
                        "PATCH", "api/contacts/updateContactTopicsOnlyRequest.json", "api/contacts/updateContactTopicsOnlyResponse.json"),

                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts/" + unreadableTopicsEmailEncoded,
                        "PATCH", "api/contacts/updateContactUnsubscribedFalseRequest.json", "api/contacts/updateContactTopicsOnlyResponse.json"),

                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts/" + deletedEmailEncoded,
                        "GET", null, "api/contacts/getDeletedContactResponse.json"),

                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts/" + emailEncoded,
                        "GET", null, "api/contacts/getContactResponse.json"),

                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts/" + contactUUIDEncoded,
                        "GET", null, "api/contacts/getContactResponse.json"),

                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts/" + emailEncoded,
                        "DELETE", null, null),

                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts/" + contactUUIDEncoded,
                        "DELETE", null, null),

                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts/" + emailEncoded,
                        "PATCH", "api/contacts/updateContactByEmailRequest.json", "api/contacts/updateContactByEmailResponse.json"),

                DataMock.build(Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts/" + contactUUIDEncoded,
                        "PATCH", "api/contacts/updateContactByIdRequest.json", "api/contacts/updateContactByIdResponse.json")
        ));

        final MailtrapConfig testConfig = new MailtrapConfig.Builder()
                .httpClient(httpClient)
                .token("dummy_token")
                .build();

        api = MailtrapClientFactory.createMailtrapClient(testConfig).contactsApi().contacts();
    }

    @Test
    void test_getContacts() {
        final ContactsListResponse response = api.getContacts(accountId, null);

        assertNotNull(response);
        assertEquals(2, response.getData().size());

        final GetContactData first = response.getData().get(0);
        assertEquals(contactUUID, first.getId());
        assertEquals("john.smith@example.com", first.getEmail());
        assertEquals(ContactStatus.SUBSCRIBED, first.getStatus());
        assertEquals(List.of(1L, 2L), first.getListIds());
        assertEquals(Map.of("first_name", "John", "last_name", "Smith"), first.getFields());
        assertEquals(1742820600230L, first.getCreatedAt());
        assertEquals(1742820600230L, first.getUpdatedAt());

        final GetContactData second = response.getData().get(1);
        assertEquals(ContactStatus.UNSUBSCRIBED, second.getStatus());
        assertEquals(List.of(3L), second.getListIds());

        assertNull(response.getPagination().getToken());
        assertNull(response.getPagination().getPrevToken());
        assertEquals("WzE3NDI5MDY5OTkxMjMsIjAxOGRkNWUzLWY2ZDItN2MwMC04ZjliLTAwMDAwMDAwMDAwMiJd",
                response.getPagination().getNextToken());
        assertNull(response.getPagination().getPrevUrl());
    }

    @Test
    void test_getContacts_bySegmentAndStatus() {
        final ContactsListFilter filter = ContactsListFilter.builder()
                .segmentId(segmentId)
                .status(ContactStatus.SUBSCRIBED)
                .perPage(1)
                .build();

        final ContactsListResponse response = api.getContacts(accountId, filter);

        assertNotNull(response);
        assertEquals(1, response.getData().size());
        assertEquals(ContactStatus.SUBSCRIBED, response.getData().get(0).getStatus());
        assertEquals(nextToken, response.getPagination().getNextToken());
    }

    @Test
    void test_getContacts_nextPageByListAndEmail() {
        final ContactsListFilter filter = ContactsListFilter.builder()
                .listId(listId)
                .email("john@")
                .token(nextToken)
                .build();

        final ContactsListResponse response = api.getContacts(accountId, filter);

        assertNotNull(response);
        assertEquals(1, response.getData().size());
        assertEquals(List.of(listId), response.getData().get(0).getListIds());
        assertEquals(nextToken, response.getPagination().getToken());
        // the last page
        assertNull(response.getPagination().getNextToken());
        assertNull(response.getPagination().getNextUrl());
    }

    @Test
    void test_getContacts_deleted() {
        final ContactsListFilter filter = ContactsListFilter.builder()
                .status(ContactStatus.DELETED)
                .build();

        final ContactsListResponse response = api.getContacts(accountId, filter);

        assertNotNull(response);
        assertEquals(1, response.getData().size());

        final GetContactData contact = response.getData().get(0);
        assertEquals(ContactStatus.DELETED, contact.getStatus());
        assertEquals(1742997912345L, contact.getDeletedAt());
        assertEquals(1744450200000L, contact.getPermanentDeletionAt());
    }

    @Test
    void test_createContact() {
        final CreateContactRequest request = new CreateContactRequest(new CreateContact(email, Map.of("first_name", "Nick"), List.of(1L, 2L)));

        final CreateContactResponse response = api.createContact(accountId, request);

        assertNotNull(response);
        assertEquals(contactUUID, response.getData().getId());
        assertEquals(email, response.getData().getEmail());
        assertEquals(ContactStatus.SUBSCRIBED, response.getData().getStatus());
        assertEquals(List.of(1L, 2L), response.getData().getListIds());
        assertEquals(2, response.getData().getSubscriptionTopics().size());
    }

    @Test
    void test_createContact_withSubscriptionTopics() {
        final CreateContact contact = CreateContact.builder()
                .email(email)
                .fields(Map.of("first_name", "Nick"))
                .listIds(List.of(1L, 2L))
                .subscriptionTopics(List.of(topicPreference(77L, ContactStatus.UNSUBSCRIBED)))
                .build();

        final CreateContactResponse response = api.createContact(accountId, new CreateContactRequest(contact));

        assertNotNull(response);
        assertEquals(
                List.of(topicPreference(77L, ContactStatus.UNSUBSCRIBED), topicPreference(78L, ContactStatus.SUBSCRIBED)),
                response.getData().getSubscriptionTopics());
    }

    @Test
    void test_getContact_byEmail() {
        final GetContactResponse response = api.getContact(accountId, email);

        assertNotNull(response);
        assertNotNull(response.getData());
        assertEquals("018dd5e3-f6d2-7c00-8f9b-e5c3f2d8a132", response.getData().getId());
        assertEquals("john.smith@example.com", response.getData().getEmail());
        assertEquals(ContactStatus.SUBSCRIBED, response.getData().getStatus());
        assertEquals(List.of(1L, 2L, 3L), response.getData().getListIds());
        assertEquals(1742820600230L, response.getData().getCreatedAt());
        assertEquals(1742820600230L, response.getData().getUpdatedAt());
        // only a Deleted contact has the two dates
        assertNull(response.getData().getDeletedAt());
        assertNull(response.getData().getPermanentDeletionAt());
        // an account without subscription topics gets no subscription_topics key
        assertNull(response.getData().getSubscriptionTopics());
    }

    @Test
    void test_getContact_withSubscriptionTopics() {
        final GetContactResponse response = api.getContact(accountId, topicsEmail);

        assertNotNull(response);
        final List<ContactSubscriptionTopic> topics = response.getData().getSubscriptionTopics();
        assertEquals(2, topics.size());
        assertEquals(77L, topics.get(0).getSubscriptionTopicId());
        assertEquals(4321L, topics.get(0).getDomainId());
        assertEquals(ContactStatus.UNSUBSCRIBED, topics.get(0).getStatus());
        assertEquals(ContactStatus.SUBSCRIBED, topics.get(1).getStatus());
    }

    @Test
    void test_getContact_withUnreadableSubscriptionTopics() {
        final GetContactResponse response = api.getContact(accountId, unreadableTopicsEmail);

        assertNotNull(response);
        assertEquals(unreadableTopicsEmail, response.getData().getEmail());
        assertNull(response.getData().getSubscriptionTopics());
    }

    @Test
    void test_getContact_deleted() {
        final GetContactResponse response = api.getContact(accountId, deletedEmail);

        assertNotNull(response);
        assertEquals(contactUUID, response.getData().getId());
        assertEquals(ContactStatus.DELETED, response.getData().getStatus());
        assertEquals(1742997912345L, response.getData().getDeletedAt());
        assertEquals(1744450200000L, response.getData().getPermanentDeletionAt());
    }

    @Test
    void test_getContact_byId() {
        final GetContactResponse response = api.getContact(accountId, contactUUID);

        assertNotNull(response);
        assertNotNull(response.getData());
        assertEquals(contactUUID, response.getData().getId());
        assertEquals(ContactStatus.SUBSCRIBED, response.getData().getStatus());
    }

    @Test
    void test_deleteContact_byEmail() {
        api.deleteContact(accountId, email);
    }

    @Test
    void test_deleteContact_byId() {
        api.deleteContact(accountId, contactUUID);
    }

    @Test
    void test_updateContact_byEmail() {
        final UpdateContactRequest request = new UpdateContactRequest(new UpdateContact(email, Map.of("first_name", "Joe"), List.of(1L, 2L), List.of(3L, 4L), false));

        final UpdateContactResponse response = api.updateContact(accountId, email, request);

        assertNotNull(response);
        assertEquals(ContactAction.UPDATED, response.getAction());
        assertEquals(ContactStatus.SUBSCRIBED, response.getData().getStatus());
    }

    @Test
    void test_updateContact_byId() {
        final UpdateContactRequest request = new UpdateContactRequest(new UpdateContact(email, Map.of("zip_code", 11111), List.of(1L, 2L), List.of(3L, 4L), false));

        final UpdateContactResponse response = api.updateContact(accountId, contactUUID, request);

        assertNotNull(response);
        assertEquals(ContactAction.UPDATED, response.getAction());
        assertEquals(ContactStatus.SUBSCRIBED, response.getData().getStatus());
    }

    @Test
    void test_updateContact_subscriptionTopicsOnly() {
        final UpdateContact contact = UpdateContact.builder()
                .subscriptionTopics(List.of(topicPreference(78L, ContactStatus.UNSUBSCRIBED)))
                .build();

        // the request fixture has no unsubscribed key, so a globally unsubscribed contact stays unsubscribed
        assertNull(contact.getUnsubscribed());
        assertFalse(contact.isUnsubscribed());

        final UpdateContactResponse response = api.updateContact(accountId, topicsEmail, new UpdateContactRequest(contact));

        assertNotNull(response);
        assertEquals(ContactAction.UPDATED, response.getAction());
        assertEquals(
                List.of(topicPreference(77L, ContactStatus.UNSUBSCRIBED), topicPreference(78L, ContactStatus.UNSUBSCRIBED)),
                response.getData().getSubscriptionTopics());
    }

    @Test
    void test_updateContact_sendsUnsubscribedFalseWhenSet() {
        final UpdateContact contact = UpdateContact.builder().unsubscribed(false).build();

        final UpdateContactResponse response = api.updateContact(accountId, unreadableTopicsEmail, new UpdateContactRequest(contact));

        assertNotNull(response);
        assertFalse(contact.isUnsubscribed());
        assertTrue(UpdateContact.builder().unsubscribed(true).build().isUnsubscribed());
    }

    private ContactSubscriptionTopic topicPreference(final long subscriptionTopicId, final ContactStatus status) {
        return ContactSubscriptionTopic.builder()
                .subscriptionTopicId(subscriptionTopicId)
                .domainId(4321L)
                .status(status)
                .build();
    }
}
