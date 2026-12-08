package br.edu.dac.chargemanager.business;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Implementação local sem dependência de servidor SMTP. TODO I3: integrar Java Mail. */
@Service
public class LoggingEmailNotificationService implements EmailNotificationService {
    private static final Logger log = LoggerFactory.getLogger(LoggingEmailNotificationService.class);

    @Override
    public void notify(String recipient, String message) {
        log.info("Notificação de e-mail simulada para {}: {}", recipient, message);
    }
}
