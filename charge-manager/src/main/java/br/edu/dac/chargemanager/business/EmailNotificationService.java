package br.edu.dac.chargemanager.business;

/** Contrato de notificação; o envio real via SMTP fica para a iteração I3. */
public interface EmailNotificationService {
    void notify(String recipient, String message);
}
