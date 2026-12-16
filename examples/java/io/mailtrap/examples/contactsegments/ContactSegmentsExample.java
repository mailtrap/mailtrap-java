package io.mailtrap.examples.contactsegments;

import io.mailtrap.api.contactsegments.ContactSegmentListFilter;
import io.mailtrap.config.MailtrapConfig;
import io.mailtrap.factory.MailtrapClientFactory;
import io.mailtrap.model.request.contactsegments.ContactSegmentCondition;
import io.mailtrap.model.request.contactsegments.CreateContactSegmentRequest;
import io.mailtrap.model.request.contactsegments.UpdateContactSegmentRequest;

import java.util.Collections;
import java.util.List;

public class ContactSegmentsExample {

    private static final String TOKEN = System.getenv("MAILTRAP_API_KEY");
    private static final long ACCOUNT_ID = Long.parseLong(System.getenv("MAILTRAP_ACCOUNT_ID"));
    private static final String NAME_FOR_CREATE = "Acme customers";
    private static final String NAME_FOR_UPDATE = "Acme clients";

    public static void main(String[] args) {
        final var config = new MailtrapConfig.Builder()
            .token(TOKEN)
            .build();

        final var client = MailtrapClientFactory.createMailtrapClient(config);

        final var contactSegments = client.contactsApi().contactSegments();

        // Segments with their conditions, oldest first. Pass null for the first page with API defaults.
        final var filter = ContactSegmentListFilter.builder().perPage(50).build();
        final var page = contactSegments.getContactSegments(ACCOUNT_ID, filter);
        page.getData().forEach(System.out::println);

        // Pass the next token with the same perPage to get the next page.
        if (page.getPagination().getNextToken() != null) {
            filter.setToken(page.getPagination().getNextToken());
            System.out.println(contactSegments.getContactSegments(ACCOUNT_ID, filter).getData());
        }

        // A contact matches when it matches every condition of at least one group. See the Contact Segments
        // section of the API docs for the fields, operators and values a condition takes.
        final var createRequest = CreateContactSegmentRequest.builder()
            .name(NAME_FOR_CREATE)
            .conditions(List.of(List.of(
                new ContactSegmentCondition("email", "ends_with", "@acme.com"))))
            .build();

        final var created = contactSegments.createContactSegment(ACCOUNT_ID, createRequest).getData();
        System.out.println(created);

        // A get by ID also returns the contact counts.
        final var byId = contactSegments.getContactSegment(ACCOUNT_ID, created.getId()).getData();
        System.out.println(byId.getStats());

        // A field left null isn't sent, so the conditions stay as they are.
        final var renamed = contactSegments.updateContactSegment(ACCOUNT_ID, created.getId(),
            UpdateContactSegmentRequest.builder().name(NAME_FOR_UPDATE).build()).getData();
        System.out.println(renamed);

        // An empty list removes all conditions.
        final var cleared = contactSegments.updateContactSegment(ACCOUNT_ID, created.getId(),
            UpdateContactSegmentRequest.builder().conditions(Collections.emptyList()).build()).getData();
        System.out.println(cleared);

        contactSegments.deleteContactSegment(ACCOUNT_ID, created.getId());
    }
}
