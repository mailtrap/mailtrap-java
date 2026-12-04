package io.mailtrap.model.request.inbound;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.mailtrap.model.AbstractModel;
import io.mailtrap.model.request.emails.Address;
import io.mailtrap.model.request.emails.EmailAttachment;
import jakarta.validation.Valid;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * Body for replying to (or reply-all-ing) an inbound message. {@code from} is
 * rejected for Mailtrap-hosted inboxes and required for custom-domain inboxes.
 */
@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InboundReplyRequest extends AbstractModel {

    @Valid
    private Address from;

    private List<@Valid Address> to;

    private List<@Valid Address> cc;

    private List<@Valid Address> bcc;

    @JsonProperty("reply_to")
    @Valid
    private Address replyTo;

    private String text;

    private String html;

    private String category;

    private List<@Valid EmailAttachment> attachments;

    private Map<String, String> headers;

    @JsonProperty("custom_variables")
    private Map<String, String> customVariables;
}
