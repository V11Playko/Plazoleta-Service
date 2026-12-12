package com.plazoleta.messagingclient.adapter;

import com.plazoleta.messagingclient.IMessagingServiceClient;
import com.plazoleta.messagingclient.dto.SmsClientRequest;
import com.plazoleta.model.exception.MessagingServiceUnavailableException;
import com.plazoleta.model.notification.gateways.ISmsNotificationPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class MessagingClientAdapter implements ISmsNotificationPort {

    private final IMessagingServiceClient messagingServiceClient;

    @Override
    public void sendSms(String phone, String message) {
        try {
            messagingServiceClient.sendSms(new SmsClientRequest(phone, message));
        } catch (RestClientException e) {
            throw new MessagingServiceUnavailableException();
        }
    }
}
