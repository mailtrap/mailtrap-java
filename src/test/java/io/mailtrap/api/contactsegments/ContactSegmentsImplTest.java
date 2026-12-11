package io.mailtrap.api.contactsegments;

import io.mailtrap.Constants;
import io.mailtrap.config.MailtrapConfig;
import io.mailtrap.factory.MailtrapClientFactory;
import io.mailtrap.model.request.contactsegments.ContactSegmentCondition;
import io.mailtrap.model.request.contactsegments.CreateContactSegmentRequest;
import io.mailtrap.model.request.contactsegments.UpdateContactSegmentRequest;
import io.mailtrap.model.response.contactsegments.ContactSegment;
import io.mailtrap.model.response.contactsegments.ContactSegmentListResponse;
import io.mailtrap.model.response.contactsegments.ContactSegmentResponse;
import io.mailtrap.model.response.contactsegments.ContactSegmentWithStats;
import io.mailtrap.testutils.BaseTest;
import io.mailtrap.testutils.DataMock;
import io.mailtrap.testutils.TestHttpClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactSegmentsImplTest extends BaseTest {

    private final long segmentId = 12L;
    private final String url = Constants.GENERAL_HOST + "/api/accounts/" + accountId + "/contacts/segments";

    private ContactSegments api;

    @BeforeEach
    public void init() {
        final TestHttpClient httpClient = new TestHttpClient(List.of(
            DataMock.build(url, "GET", null, "api/contactsegments/listContactSegmentsResponse.json"),

            DataMock.build(url, "GET", null, "api/contactsegments/listContactSegmentsPageResponse.json",
                Map.of("per_page", 1, "token", 2)),

            DataMock.build(url, "POST", "api/contactsegments/createContactSegmentRequest.json",
                "api/contactsegments/contactSegmentResponse.json"),

            DataMock.build(url, "POST", "api/contactsegments/createContactSegmentWithoutConditionsRequest.json",
                "api/contactsegments/contactSegmentWithoutConditionsResponse.json"),

            DataMock.build(url + "/" + segmentId, "GET", null, "api/contactsegments/getContactSegmentResponse.json"),

            DataMock.build(url + "/" + segmentId, "PATCH", "api/contactsegments/updateContactSegmentNameRequest.json",
                "api/contactsegments/updatedContactSegmentResponse.json"),

            DataMock.build(url + "/" + segmentId, "PATCH", "api/contactsegments/updateContactSegmentClearConditionsRequest.json",
                "api/contactsegments/clearedContactSegmentResponse.json"),

            DataMock.build(url + "/" + segmentId, "PATCH", "api/contactsegments/updateContactSegmentConditionsRequest.json",
                "api/contactsegments/updatedContactSegmentResponse.json"),

            DataMock.build(url + "/" + segmentId, "DELETE", null, null)
        ));

        final MailtrapConfig testConfig = new MailtrapConfig.Builder()
            .httpClient(httpClient)
            .token("dummy_token")
            .build();

        api = MailtrapClientFactory.createMailtrapClient(testConfig).contactsApi().contactSegments();
    }

    @Test
    void test_getContactSegments() {
        final ContactSegmentListResponse response = api.getContactSegments(accountId, null);

        assertNotNull(response);
        assertEquals(2, response.getData().size());

        final ContactSegment first = response.getData().get(0);
        assertEquals(segmentId, first.getId());
        assertEquals("Engaged Acme customers", first.getName());
        assertEquals(2, first.getConditions().size());
        assertEquals(new ContactSegmentCondition("fields.company", "ci_contain", "acme"), first.getConditions().get(0).get(0));
        assertEquals(OffsetDateTime.of(2026, 11, 20, 10, 15, 30, 123_000_000, ZoneOffset.UTC), first.getCreatedAt());
        assertEquals(OffsetDateTime.of(2026, 11, 21, 8, 2, 11, 456_000_000, ZoneOffset.UTC), first.getUpdatedAt());

        // the inner conditions of a campaign event read back as lists and maps
        final ContactSegmentCondition campaignEvent = first.getConditions().get(1).get(0);
        assertEquals("contact_events", campaignEvent.getName());
        assertEquals("nested_contain", campaignEvent.getOperator());
        final List<?> innerConditions = (List<?>) campaignEvent.getValue();
        assertEquals(3, innerConditions.size());
        assertEquals(Map.of("name", "event_type", "operator", "equal", "value", "open"), innerConditions.get(0));
        final Map<?, ?> optionalCampaign = (Map<?, ?>) innerConditions.get(1);
        assertTrue(optionalCampaign.containsKey("value"));
        assertNull(optionalCampaign.get("value"));

        final ContactSegment second = response.getData().get(1);
        assertTrue(second.getConditions().isEmpty());

        assertEquals(1, response.getPagination().getToken());
        assertNull(response.getPagination().getPrevToken());
        assertNull(response.getPagination().getNextToken());
    }

    @Test
    void test_getContactSegments_paginated() {
        final ContactSegmentListResponse response = api.getContactSegments(accountId,
            ContactSegmentListFilter.builder().perPage(1).token(2).build());

        assertNotNull(response);
        assertEquals(1, response.getData().size());
        assertEquals(2, response.getPagination().getToken());
        assertEquals(1, response.getPagination().getPrevToken());
        assertEquals(3, response.getPagination().getNextToken());
    }

    @Test
    void test_createContactSegment() {
        final List<ContactSegmentCondition> campaignEvent = List.of(
            new ContactSegmentCondition("event_type", "equal", "open"),
            new ContactSegmentCondition("campaign_id", "optional_equal", null),
            new ContactSegmentCondition("created_at", "within_last_day", 30));

        final CreateContactSegmentRequest request = CreateContactSegmentRequest.builder()
            .name("Engaged Acme customers")
            .conditions(List.of(
                List.of(
                    new ContactSegmentCondition("fields.company", "ci_contain", "acme"),
                    new ContactSegmentCondition("email", "ends_with", "@acme.com")),
                List.of(new ContactSegmentCondition("contact_events", "nested_contain", campaignEvent))))
            .build();

        final ContactSegmentResponse response = api.createContactSegment(accountId, request);

        assertNotNull(response);
        assertEquals(segmentId, response.getData().getId());
        assertEquals("Engaged Acme customers", response.getData().getName());
        assertEquals(2, response.getData().getConditions().size());
    }

    @Test
    void test_createContactSegment_withoutConditions() {
        final CreateContactSegmentRequest request = CreateContactSegmentRequest.builder()
            .name("Spring sale audience")
            .build();

        final ContactSegmentResponse response = api.createContactSegment(accountId, request);

        assertNotNull(response);
        assertEquals(13L, response.getData().getId());
        assertTrue(response.getData().getConditions().isEmpty());
    }

    @Test
    void test_getContactSegment() {
        final ContactSegmentWithStats segment = api.getContactSegment(accountId, segmentId).getData();

        assertNotNull(segment);
        assertEquals(segmentId, segment.getId());
        assertEquals("Engaged Acme customers", segment.getName());
        assertEquals(2, segment.getConditions().size());
        assertEquals(340, segment.getStats().getContactsCount());
        assertEquals(310, segment.getStats().getSubscribedContactsCount());
    }

    @Test
    void test_updateContactSegment_nameOnly() {
        // the request fixture has no conditions key, so the segment keeps its conditions
        final UpdateContactSegmentRequest request = UpdateContactSegmentRequest.builder()
            .name("Acme customers")
            .build();

        final ContactSegmentResponse response = api.updateContactSegment(accountId, segmentId, request);

        assertNotNull(response);
        assertEquals("Acme customers", response.getData().getName());
        assertEquals(2, response.getData().getConditions().size());
    }

    @Test
    void test_updateContactSegment_clearConditions() {
        // the request fixture has "conditions": [] and no name key
        final UpdateContactSegmentRequest request = UpdateContactSegmentRequest.builder()
            .conditions(Collections.emptyList())
            .build();

        final ContactSegmentResponse response = api.updateContactSegment(accountId, segmentId, request);

        assertNotNull(response);
        assertEquals("Acme customers", response.getData().getName());
        assertTrue(response.getData().getConditions().isEmpty());
    }

    @Test
    void test_updateContactSegment_withConditionsFromGet() {
        // conditions read from a response go back unchanged, the null value of an inner condition included
        final List<List<ContactSegmentCondition>> conditions = api.getContactSegment(accountId, segmentId)
            .getData().getConditions();

        final ContactSegmentResponse response = api.updateContactSegment(accountId, segmentId,
            UpdateContactSegmentRequest.builder().conditions(conditions).build());

        assertNotNull(response);
        assertEquals(conditions, response.getData().getConditions());
    }

    @Test
    void test_deleteContactSegment() {
        assertDoesNotThrow(() -> api.deleteContactSegment(accountId, segmentId));
    }
}
