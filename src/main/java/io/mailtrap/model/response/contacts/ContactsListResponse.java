package io.mailtrap.model.response.contacts;

import lombok.Data;

import java.util.List;

/**
 * A page of contacts, wrapped as {@code data} alongside cursor pagination metadata.
 * The list doesn't return subscription topic preferences: {@code subscriptionTopics} is always
 * {@code null} here. Get a single contact to read them.
 */
@Data
public class ContactsListResponse {

    private List<GetContactData> data;

    private ContactsPagination pagination;

}
