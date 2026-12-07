package io.mailtrap;

import io.mailtrap.model.request.emails.Address;
import io.mailtrap.model.request.emails.MailtrapMail;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MailtrapValidatorTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private final MailtrapValidator mailtrapValidator = new MailtrapValidator(validator);

    @Test
    void validate_WithValidObject_ShouldReturnEmptyMap() {
        final Address validAddress = new Address("mail+123@gmail.com");

        Map<String, String> errors = mailtrapValidator.validate(validAddress);

        assertEquals(0, errors.size());
    }

    @Test
    void validate_WithInvalidObject_ShouldReturnErrorsMap() {
        final Address invalidAddress = new Address("qwerty");

        final Map<String, String> errors = mailtrapValidator.validate(invalidAddress);

        assertEquals(1, errors.size());
        assertEquals("must be a well-formed email address", errors.get("email"));
    }

    @Test
    void validateAndGetViolationsAsString_WithValidObject_ShouldReturnEmptyString() {
        final Address validAddress = new Address("mail+123@gmail.com");

        final String violationsAsString = mailtrapValidator.validateAndGetViolationsAsString(validAddress);

        assertEquals("", violationsAsString);
    }

    @Test
    void validateAndGetViolationsAsString_WithInvalidObject_ShouldReturnConcatenatedString() {
        final Address invalidAddress = new Address("qwerty");

        final String violationsAsString = mailtrapValidator.validateAndGetViolationsAsString(invalidAddress);

        assertEquals("email=must be a well-formed email address", violationsAsString);
    }

    @Test
    void validate_WithInvalidAddressInList_ShouldReturnNestedError() {
        final MailtrapMail mail = MailtrapMail.builder()
                .from(new Address("sender@example.com"))
                .to(List.of(new Address("recipient@example.com"), new Address("qwerty")))
                .build();

        final Map<String, String> errors = mailtrapValidator.validate(mail);

        assertEquals(1, errors.size());
        assertEquals("must be a well-formed email address", errors.get("to[1].email"));
    }

}
