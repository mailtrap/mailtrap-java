package io.mailtrap.examples.contacts;

import io.mailtrap.api.contacts.ContactsListFilter;
import io.mailtrap.config.MailtrapConfig;
import io.mailtrap.factory.MailtrapClientFactory;
import io.mailtrap.model.response.contacts.ContactStatus;

public class ListContactsExample {

    private static final String TOKEN = System.getenv("MAILTRAP_API_KEY");
    private static final long ACCOUNT_ID = Long.parseLong(System.getenv("MAILTRAP_ACCOUNT_ID"));
    private static final long SEGMENT_ID = 1L;

    public static void main(String[] args) {
        final var config = new MailtrapConfig.Builder()
            .token(TOKEN)
            .build();

        final var client = MailtrapClientFactory.createMailtrapClient(config);

        final var contacts = client.contactsApi().contacts();

        // The first page of all contacts. Pass null for the API defaults.
        System.out.println(contacts.getContacts(ACCOUNT_ID, null).getData());

        // The subscribed contacts of a segment. A contact must match every filter that is set.
        final var filter = ContactsListFilter.builder()
            .segmentId(SEGMENT_ID)
            .status(ContactStatus.SUBSCRIBED)
            .perPage(10)
            .build();

        final var page = contacts.getContacts(ACCOUNT_ID, filter);
        page.getData().forEach(System.out::println);

        // Pass the next token with the same filters to get the next page. It is null when a page comes
        // back with fewer contacts than perPage; a full page always gets one, so the next page can be empty.
        final var nextToken = page.getPagination().getNextToken();
        if (nextToken != null) {
            filter.setToken(nextToken);
            System.out.println(contacts.getContacts(ACCOUNT_ID, filter).getData());
        }

        // Deleted contacts are kept until the billing cycle ends. The list returns them only with the DELETED status.
        final var deletedFilter = ContactsListFilter.builder()
            .status(ContactStatus.DELETED)
            .build();

        contacts.getContacts(ACCOUNT_ID, deletedFilter).getData().forEach(contact ->
            System.out.println(contact.getEmail() + " is deleted permanently at " + contact.getPermanentDeletionAt()));
    }
}
