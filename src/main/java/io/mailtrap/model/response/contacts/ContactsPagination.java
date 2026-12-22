package io.mailtrap.model.response.contacts;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Cursor pagination metadata returned with the contacts list. Tokens are opaque cursors, not
 * page numbers, and there is no total count.
 */
@Data
public class ContactsPagination {

    /**
     * The cursor of the current page, or {@code null} on the first page.
     */
    private String token;

    /**
     * Always {@code null}: the contacts list can't be walked backwards.
     */
    @JsonProperty("prev_token")
    private String prevToken;

    /**
     * Cursor of the next page, or {@code null} when a page comes back with fewer contacts than
     * {@code perPage}. A full page always gets a cursor, so the page after it can be empty.
     */
    @JsonProperty("next_token")
    private String nextToken;

    @JsonProperty("first_url")
    private String firstUrl;

    /**
     * Always {@code null}: the contacts list can't be walked backwards.
     */
    @JsonProperty("prev_url")
    private String prevUrl;

    @JsonProperty("current_url")
    private String currentUrl;

    @JsonProperty("next_url")
    private String nextUrl;

}
