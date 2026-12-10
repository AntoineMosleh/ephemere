package fr.ephemere.identity.infrastructure;

import fr.ephemere.identity.application.port.MagicLinkSender;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.MagicLinkPolicy;
import fr.ephemere.identity.domain.MagicLinkToken;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Sends the magic link by e-mail. The token goes in the URL fragment (#), which browsers never send to a server.
 * The e-mail holds the link and nothing else about the person.
 */
@Component
@EnableConfigurationProperties(MagicLinkMailProperties.class)
class MailMagicLinkSender implements MagicLinkSender {

    private static final String SIGN_IN_PAGE = "/connexion";
    private static final String SUBJECT = "Ton lien de connexion à Éphémère";
    private static final String TEXT = """
            Bonsoir,

            Voici ton lien pour te connecter à Éphémère. Il est valable %d minutes et ne sert qu'une fois :

            %s

            Si tu n'as rien demandé, ignore simplement cet e-mail.
            """;

    private final JavaMailSender mailSender;
    private final MagicLinkMailProperties properties;

    MailMagicLinkSender(JavaMailSender mailSender, MagicLinkMailProperties properties) {
        this.mailSender = mailSender;
        this.properties = properties;
    }

    @Override
    public void send(EmailAddress to, MagicLinkToken token) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(properties.sender());
        mail.setTo(to.value());
        mail.setSubject(SUBJECT);
        mail.setText(TEXT.formatted(MagicLinkPolicy.VALIDITY.toMinutes(), linkFor(token)));
        mailSender.send(mail);
    }

    private String linkFor(MagicLinkToken token) {
        return UriComponentsBuilder.fromUri(properties.frontUrl())
                .path(SIGN_IN_PAGE)
                .fragment("token=" + token.value())
                .toUriString();
    }
}
