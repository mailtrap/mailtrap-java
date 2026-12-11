package io.mailtrap.model.request.contactsegments;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One condition of a contact segment. Used both in segment requests and in segment responses.
 * See the Contact Segments section of the API docs for the fields, operators and values a
 * condition takes; the API answers an invalid condition with {@code 422}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactSegmentCondition {

    /**
     * The field the condition checks, for example {@code email} or {@code fields.company}.
     */
    private String name;

    /**
     * One of the operators the field allows, for example {@code ci_contain}.
     */
    private String operator;

    /**
     * Any JSON value the operator takes: a string, a number, a list, {@code null}, or the inner
     * conditions of a campaign event (read back as lists and maps). Sent as given, a
     * {@code null} or an empty value included.
     */
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private Object value;

}
