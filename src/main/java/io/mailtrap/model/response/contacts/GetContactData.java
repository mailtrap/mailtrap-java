package io.mailtrap.model.response.contacts;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.mailtrap.model.request.contacts.ContactSubscriptionTopic;
import java.util.List;
import java.util.Map;
import lombok.Data;

@Data
public class GetContactData {

    private String id;

    private String email;

    private Map<String, Object> fields;

    @JsonProperty("list_ids")
    private List<Long> listIds;

    private ContactStatus status;

    @JsonProperty("created_at")
    private Long createdAt;

    @JsonProperty("updated_at")
    private Long updatedAt;

    /**
     * Deletion time as a Unix timestamp in milliseconds. Only on a contact with the
     * {@link ContactStatus#DELETED} status, otherwise {@code null}.
     */
    @JsonProperty("deleted_at")
    private Long deletedAt;

    /**
     * When the billing cycle ends and the contact is deleted permanently, as a Unix timestamp in
     * milliseconds. Only on a contact with the {@link ContactStatus#DELETED} status, otherwise
     * {@code null}.
     */
    @JsonProperty("permanent_deletion_at")
    private Long permanentDeletionAt;

    /**
     * The contact's subscription topic preferences, one entry per topic and sending domain it
     * covers. {@code null} when the account doesn't have subscription topics, or when the
     * preferences couldn't be read: then retry, rather than take the contact as subscribed.
     * Always {@code null} in contacts from
     * {@link io.mailtrap.api.contacts.Contacts#getContacts}: the list doesn't return the preferences.
     */
    @JsonProperty("subscription_topics")
    private List<ContactSubscriptionTopic> subscriptionTopics;

}
