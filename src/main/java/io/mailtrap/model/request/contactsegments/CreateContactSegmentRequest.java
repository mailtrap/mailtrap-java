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
 * Attributes used to create a contact segment. {@code name} is required.
 */
@Data
@Builder
@NoArgsConstructor
// Private: new fields go through the builder, so the public constructors keep their signatures
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateContactSegmentRequest extends AbstractModel {

    /**
     * Name of the segment, unique among the account's segments.
     */
    private String name;

    /**
     * Groups of conditions: a contact matches when it matches every condition of at least one
     * group. Left out when {@code null}, so the segment has no conditions.
     */
    private List<List<ContactSegmentCondition>> conditions;

}
