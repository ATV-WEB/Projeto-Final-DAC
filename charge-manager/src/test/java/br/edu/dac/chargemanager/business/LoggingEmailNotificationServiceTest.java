package br.edu.dac.chargemanager.business;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class LoggingEmailNotificationServiceTest {
    @Test
    void notificationStubDoesNotRequireAnSmtpServer() {
        var service = new LoggingEmailNotificationService();

        assertDoesNotThrow(() -> service.notify("recipient@example.test", "I1 stub"));
    }
}
