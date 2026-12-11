package io.mailtrap.model.response.contacts;

import lombok.Data;

import java.util.List;

/**
 * A page of contacts, wrapped as {@code data} alongside cursor pagination metadata.
 */
@Data
public class ContactsListResponse {

    private List<GetContactData> data;

    private ContactsPagination pagination;

}
