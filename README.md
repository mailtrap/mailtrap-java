# Mailtrap Java client - Official

![JDK 11+](https://img.shields.io/badge/JDK-11%2B-green?style=flat)
[![Maven Central](https://img.shields.io/maven-central/v/io.mailtrap/mailtrap-java.svg?style=flat)](https://central.sonatype.com/artifact/io.mailtrap/mailtrap-java)

## Prerequisites

To get the most of this official Mailtrap.io Java SDK:

- [Create a Mailtrap account](https://mailtrap.io/signup)
- [Verify your domain](https://mailtrap.io/sending/domains)

## Install package

As a Maven dependency:

```xml

<dependency>
    <groupId>io.mailtrap</groupId>
    <artifactId>mailtrap-java</artifactId>
    <version>1.12.0</version>
</dependency>
```

As a Gradle Groovy dependency:

```groovy
implementation 'io.mailtrap:mailtrap-java:1.12.0'
```

As a Gradle Kotlin DSL dependency:

```kotlin
implementation("io.mailtrap:mailtrap-java:1.12.0")
```

## Usage

### Minimal usage (Transactional sending)

The quickest way to send a single transactional email with only the required parameters:

```java
import io.mailtrap.client.MailtrapClient;
import io.mailtrap.config.MailtrapConfig;
import io.mailtrap.factory.MailtrapClientFactory;
import io.mailtrap.model.request.emails.Address;
import io.mailtrap.model.request.emails.MailtrapMail;

import java.util.List;

public class MailtrapJavaSDKTest {

    private static final String TOKEN = "<YOUR MAILTRAP TOKEN>";
    private static final String SENDER_EMAIL = "sender@domain.com";
    private static final String RECIPIENT_EMAIL = "recipient@domain.com";

    public static void main(String[] args) {
        final MailtrapConfig config = new MailtrapConfig.Builder()
            .token(TOKEN)
            .build();

        final MailtrapClient client = MailtrapClientFactory.createMailtrapClient(config);

        final MailtrapMail mail = MailtrapMail.builder()
            .from(new Address(SENDER_EMAIL))
            .to(List.of(new Address(RECIPIENT_EMAIL)))
            .subject("Hello from Mailtrap Sending!")
            .text("Welcome to Mailtrap Sending!")
            .build();

        // Send an email using Mailtrap Sending API
        try {
            System.out.println(client.send(mail));
        } catch (Exception e) {
            System.out.println("Caught exception : " + e);
        }
    }
}
```

### Sandbox vs Production (easy switching)

Mailtrap lets you test safely in the Email Sandbox and then switch to Production (Sending) with one flag.

Example config init:

```java
        final MailtrapConfig config = new MailtrapConfig.Builder()
    .token("<YOUR MAILTRAP TOKEN>")
    .sandbox(true)
    .sandboxId(123456)
    .build();
```

Bootstrap logic:

```java
import io.mailtrap.client.MailtrapClient;
import io.mailtrap.config.MailtrapConfig;
import io.mailtrap.factory.MailtrapClientFactory;
import io.mailtrap.model.request.emails.Address;
import io.mailtrap.model.request.emails.MailtrapMail;

import java.util.List;

public class MailtrapJavaSDKSandboxTest {

    private static final String TOKEN = "<YOUR MAILTRAP TOKEN>";
    private static final String SENDER_EMAIL = "sender@domain.com";
    private static final String RECIPIENT_EMAIL = "recipient@domain.com";
    private static final long SANDBOX_ID = 1L;

    public static void main(String[] args) {
        final MailtrapConfig config = new MailtrapConfig.Builder()
            .token(TOKEN)
            .sandbox(true)
            .sandboxId(SANDBOX_ID)
            .build();

        final MailtrapClient client = MailtrapClientFactory.createMailtrapClient(config);

        final MailtrapMail mail = MailtrapMail.builder()
            .from(new Address(SENDER_EMAIL))
            .to(List.of(new Address(RECIPIENT_EMAIL)))
            .subject("Hello from Mailtrap Sandbox Sending!")
            .text("Welcome to Mailtrap Sandbox Sending!")
            .build();

        // Send an email using Mailtrap Sending API
        try {
            System.out.println(client.send(mail));
        } catch (Exception e) {
            System.out.println("Caught exception : " + e);
        }
    }
}
```

Bulk stream example (optional) differs only by setting `.bulk(true)` instead of `.sandbox(true)`:

```java
        final MailtrapConfig config = new MailtrapConfig.Builder()
    .token(TOKEN)
    .bulk(true)
    .build();
```

Alternatively, you can switch between Sandbox, Production and Bulk sending from client directly

```java
import io.mailtrap.client.MailtrapClient;
import io.mailtrap.config.MailtrapConfig;
import io.mailtrap.factory.MailtrapClientFactory;
import io.mailtrap.model.request.emails.Address;
import io.mailtrap.model.request.emails.MailtrapMail;

import java.util.List;

public class SwitchSendFromClient {

    private static final String TOKEN = "<YOUR MAILTRAP TOKEN>";
    private static final String SENDER_EMAIL = "sender@domain.com";
    private static final String RECIPIENT_EMAIL = "recipient@domain.com";
    private static final long SANDBOX_ID = 1L;

    public static void main(String[] args) {
        // Minimal config init, just token
        final MailtrapConfig config = new MailtrapConfig.Builder()
            .token(TOKEN)
            .build();

        final MailtrapClient client = MailtrapClientFactory.createMailtrapClient(config);

        final MailtrapMail mail = MailtrapMail.builder()
            .from(new Address(SENDER_EMAIL))
            .to(List.of(new Address(RECIPIENT_EMAIL)))
            .subject("Hello from Mailtrap Sending!")
            .text("Welcome to Mailtrap Sending!")
            .build();
        
        // Production send
        client.send(mail);
        
        // Bulk send
        client.switchToBulkSendingApi();
        client.send(mail);
        
        // Sandbox send
        client.switchToEmailSandboxApi(SANDBOX_ID);
        client.send(mail);
    }

}
```

### Full-featured usage example

```java
import io.mailtrap.config.MailtrapConfig;
import io.mailtrap.factory.MailtrapClientFactory;
import io.mailtrap.model.request.emails.Address;
import io.mailtrap.model.request.emails.EmailAttachment;
import io.mailtrap.model.request.emails.MailtrapMail;
import io.mailtrap.model.response.emails.SendResponse;

import java.io.InputStream;
import java.util.Base64;
import java.util.List;
import java.util.Map;

public class FullFeaturedExample {

    private static final String TOKEN = "<YOUR MAILTRAP TOKEN>";
    private static final String SENDER_EMAIL = "sender@domain.com";
    private static final String RECIPIENT_EMAIL = "recipient@domain.com";
    private static final String REPLY_TO_EMAIL = "reply_to@domain.com";

    public static void main(String[] args) {
        final var config = new MailtrapConfig.Builder()
                .token(TOKEN)
            //by default both `bulk` and `sandbox` are null, `sandboxId` is null
                .build();

        final var client = MailtrapClientFactory.createMailtrapClient(config);

        final String welcomeImage = readAndEncodeAttachment("welcome.png");

        final var mail = MailtrapMail.builder()
                .category("Test message")
                .customVariables(Map.of(
                        "hello", "world",
                        "year", "2024",
                        "anticipated", "true"
                ))
                .from(new Address(SENDER_EMAIL))
                .to(List.of(new Address(RECIPIENT_EMAIL)))
                .replyTo(new Address(REPLY_TO_EMAIL, "Reply To"))
                .subject("Hello from Mailtrap!")
                .html("""
                        <!doctype html>
                        <html>
                          <head>
                            <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
                          </head>
                          <body style="font-family: sans-serif;">
                            <div style="display: block; margin: auto; max-width: 600px;" class="main">
                              <h1 style="font-size: 18px; font-weight: bold; margin-top: 20px">Congrats for sending test email with Mailtrap!</h1>
                              <p>Inspect it using the tabs you see above and learn how this email can be improved.</p>
                              <img alt="Inspect with Tabs" src="cid:welcome.png" style="width: 100%;">
                              <p>Now send your email using our fake SMTP server and integration of your choice!</p>
                              <p>Good luck! Hope it works.</p>
                            </div>
                            <!-- Example of invalid for email html/css, will be detected by Mailtrap: -->
                            <style>
                              .main { background-color: white; }
                              a:hover { border-left-width: 1em; min-height: 2em; }
                            </style>
                          </body>
                        </html>
                        """)
                .attachments(List.of(EmailAttachment.builder()
                        .filename("welcome.png")
                        .contentId("welcome.png")
                        .disposition("inline")
                        .content(welcomeImage)
                        .build()))
                .build();

        // Custom email headers (optional)
        final Map<String, String> headers = mail.getHeaders();
        headers.put("X-Message-Source", "domain.com");
        headers.put("X-Mailer", "Mailtrap Java Client");


        try {
            final SendResponse response = client.sendingApi().emails().send(mail);
            System.out.println(response);
        }catch (final Exception e) {
            System.err.println("Failed to send mail: " + e.getMessage());
        }


        // OR Template email sending

        
        final var templateMail = MailtrapMail.builder()
            .from(new Address("John Doe", SENDER_EMAIL))
            .to(List.of(new Address("Jane Doe", RECIPIENT_EMAIL)))
            .templateUuid("813e39db-0000-0000-0000-0e6ba8b1fe88")
            .templateVariables(Map.of(
                "user_name", "Jack Sparrow",
                "next_step_link", "https://mailtrap.io/",
                "get_started_link", "https://mailtrap.io/",
                "integer", 123,
                "boolean", false
            ))
            .build();

        try {
            final SendResponse response = client.sendingApi().emails().send(templateMail);
            System.out.println(response);
        }catch (final Exception e) {
            System.err.println("Failed to send mail: " + e.getMessage());
        }

    }

    private static String readAndEncodeAttachment(final String filename) {
        try (final InputStream inputStream = FullFeaturedExample.class.getClassLoader().getResourceAsStream(filename)) {
            if (inputStream == null) {
                return "";
            }
            return Base64.getEncoder().encodeToString(inputStream.readAllBytes());
        } catch (final Exception e) {
            return "";
        }
    }
}
```

Refer to the [`examples`](examples) folder for the source code of this and other advanced examples.

### API Reference and supported functionality

You can find the [Mailtrap Java API reference](https://mailtrap.github.io/mailtrap-java/index.html) documentation.

### General API

- [Account Accesses](examples/java/io/mailtrap/examples/general/AccountAccessExample.java)
- [Accounts](examples/java/io/mailtrap/examples/general/AccountsExample.java)
- [Permissions](examples/java/io/mailtrap/examples/general/PermissionsExample.java)
- [Billing](examples/java/io/mailtrap/examples/general/BillingExample.java)
- [API Tokens](examples/java/io/mailtrap/examples/general/ApiTokensExample.java)
- [Webhooks](examples/java/io/mailtrap/examples/webhooks/WebhooksExample.java)
- [Verifying webhook signatures](examples/java/io/mailtrap/examples/webhooks/WebhookSignatureExample.java)

### Organizations API

- [Sub-Accounts](examples/java/io/mailtrap/examples/organizations/SubAccountsExample.java)

### Sending API

- [Advanced](examples/java/io/mailtrap/examples/sending/EverythingExample.java)
- [Minimal](examples/java/io/mailtrap/examples/sending/MinimalExample.java)
- [Error handling](examples/java/io/mailtrap/examples/sending/ErrorsExample.java)
- [Send using template](examples/java/io/mailtrap/examples/sending/TemplateExample.java)
- [Batch](examples/java/io/mailtrap/examples/sending/BatchExample.java)
- [Domains](examples/java/io/mailtrap/examples/domains/DomainsExample.java)
- [Company Info](examples/java/io/mailtrap/examples/companyinfo/CompanyInfoExample.java)
- [Suppressions](examples/java/io/mailtrap/examples/suppressions/SuppressionsExample.java)
- [Tracking Opt-outs](examples/java/io/mailtrap/examples/trackingoptouts/TrackingOptOutsExample.java)
- [Stats](examples/java/io/mailtrap/examples/sending/StatsExample.java)
- [Email Logs](examples/java/io/mailtrap/examples/emaillogs/EmailLogsExample.java)

### Email Sandbox API

- [Attachments](examples/java/io/mailtrap/examples/sandbox/AttachmentsExample.java)
- [Sandboxes](examples/java/io/mailtrap/examples/sandbox/SandboxesExample.java)
- [Messages](examples/java/io/mailtrap/examples/sandbox/MessagesExample.java)
- [Projects](examples/java/io/mailtrap/examples/sandbox/ProjectsExample.java)
- [Sandbox send using template](examples/java/io/mailtrap/examples/sandbox/EmailExample.java)
- [Batch](examples/java/io/mailtrap/examples/sandbox/BatchExample.java)

### Inbound Email API

- [Folders](examples/java/io/mailtrap/examples/inbound/InboundFoldersExample.java)
- [Inboxes](examples/java/io/mailtrap/examples/inbound/InboundInboxesExample.java)
- [Messages](examples/java/io/mailtrap/examples/inbound/InboundMessagesExample.java)
- [Threads](examples/java/io/mailtrap/examples/inbound/InboundThreadsExample.java)
- [Forward Rules](examples/java/io/mailtrap/examples/inbound/InboundForwardRulesExample.java)

### Bulk Sending API

- [Bulk send](examples/java/io/mailtrap/examples/bulk/BulkSendExample.java)
- [Batch](examples/java/io/mailtrap/examples/bulk/BatchExample.java)

### Contacts API

- [Contacts](examples/java/io/mailtrap/examples/contacts/ContactsExample.java)
- [List Contacts](examples/java/io/mailtrap/examples/contacts/ListContactsExample.java)
- [Contact Lists](examples/java/io/mailtrap/examples/contactlists/ContactListsExample.java)
- [Contact Segments](examples/java/io/mailtrap/examples/contactsegments/ContactSegmentsExample.java)
- [Contact Exports](examples/java/io/mailtrap/examples/contactexports/ContactExportsExample.java)
- [Contact Fields](examples/java/io/mailtrap/examples/contactfields/ContactFieldsExample.java)
- [Contact Imports](examples/java/io/mailtrap/examples/contactimports/ContactImportsExample.java)

### Email Templates API

- [Templates (experimental)](examples/java/io/mailtrap/examples/templates/TemplatesExample.java)
- [Email Templates](examples/java/io/mailtrap/examples/emailtemplates/EmailTemplatesExample.java)

### Email Marketing API

- [Email Campaigns](examples/java/io/mailtrap/examples/emailcampaigns/EmailCampaignsExample.java)
- [Marketing Stats](examples/java/io/mailtrap/examples/marketingstats/MarketingStatsExample.java)
- [Subscription Topics](examples/java/io/mailtrap/examples/subscriptiontopics/SubscriptionTopicsExample.java)

### Renamed APIs

The SDK now uses the product's names: Email Testing inboxes are **sandboxes** and sending domains are **domains**. The old
entry points still work and call the same endpoints, but they are marked `@Deprecated(since = "1.11.0")` and will be
removed in a future major release. Types such as `MailtrapEmailTestingApi`, `Inboxes`, `InboxResponse`, `SendingDomains`
and `SendingDomainsResponse` keep their names until that release.

| Old | New |
|-----|-----|
| `client.testingApi()` | `client.sandboxApi()` |
| `client.switchToEmailTestingApi(inboxId)` | `client.switchToEmailSandboxApi(sandboxId)` |
| `new MailtrapConfig.Builder().inboxId(id)` | `new MailtrapConfig.Builder().sandboxId(id)` |
| `config.getInboxId()` | `config.getSandboxId()` |
| `Constants.EMAIL_TESTING_SEND_HOST` | `Constants.EMAIL_SANDBOX_SEND_HOST` |
| `sandboxApi().inboxes()` | `sandboxApi().sandboxes()` |
| `createInbox(accountId, projectId, request)` | `createSandbox(accountId, projectId, request)` |
| `getInboxAttributes(accountId, inboxId)` | `getSandboxAttributes(accountId, sandboxId)` |
| `updateInbox(accountId, inboxId, request)` | `updateSandbox(accountId, sandboxId, request)` |
| `deleteInbox(accountId, inboxId)` | `deleteSandbox(accountId, sandboxId)` |
| `cleanInbox(accountId, inboxId)` | `cleanSandbox(accountId, sandboxId)` |
| `getInboxes(accountId)` | `getSandboxes(accountId)` |
| `sendingApi().domains().getSendingDomains(accountId)` | `sendingApi().domains().getDomains(accountId)` |
| `getSendingDomain(accountId, sendingDomainId)` | `getDomain(accountId, domainId)` |
| `sendSendingDomainsSetupInstructions(accountId, sendingDomainId, request)` | `sendDomainSetupInstructions(accountId, domainId, request)` |
| `deleteSendingDomain(accountId, sendingDomainId)` | `deleteDomain(accountId, domainId)` |

## Contributing

Bug reports and pull requests are welcome on [GitHub](https://github.com/mailtrap/mailtrap-java). This project is intended to be a safe, welcoming space for collaboration, and contributors are expected to adhere to the [code of conduct](CODE_OF_CONDUCT.md).

### Build
- Install [direnv](https://direnv.net/)
- Install [asdf](https://asdf-vm.com/)
- Install [asdf-java](https://github.com/halcyon/asdf-java) plugin
- Install [asdf-maven](https://github.com/halcyon/asdf-maven) plugin

## License

The package is available as open source under the terms of the [MIT License](https://opensource.org/licenses/MIT).

## Code of Conduct

Everyone interacting in the Mailtrap project's codebases, issue trackers, chat rooms and mailing lists is expected to follow the [code of conduct](CODE_OF_CONDUCT.md).
