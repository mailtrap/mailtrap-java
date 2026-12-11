package io.mailtrap.model.request.contactsegments;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.mailtrap.model.AbstractModel;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Attributes used to update a contact segment. Only the fields that are set are sent: a field
 * left {@code null} keeps its value.
 */
@Data
@Builder
@NoArgsConstructor
// Private: new fields go through the builder, so the public constructors keep their signatures
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UpdateContactSegmentRequest extends AbstractModel {

    /**
     * New name of the segment, unique among the account's segments.
     */
    private String name;

    /**
     * Replaces all conditions of the segment. An empty list removes them.
     */
    private List<List<ContactSegmentCondition>> conditions;

}
