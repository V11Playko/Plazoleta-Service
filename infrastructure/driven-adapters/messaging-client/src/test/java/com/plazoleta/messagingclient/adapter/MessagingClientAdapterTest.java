package com.plazoleta.messagingclient.adapter;

import com.plazoleta.messagingclient.IMessagingServiceClient;
import com.plazoleta.messagingclient.dto.SmsClientRequest;
import com.plazoleta.model.exception.MessagingServiceUnavailableException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MessagingClientAdapterTest {

    @Mock
    private IMessagingServiceClient messagingServiceClient;

    @InjectMocks
    private MessagingClientAdapter messagingClientAdapter;

    @Test
    void sendSms_shouldCallMessagingServiceWithPhoneAndMessage() {
        messagingClientAdapter.sendSms("3001234567", "Your order is ready");

        ArgumentCaptor<SmsClientRequest> captor = ArgumentCaptor.forClass(SmsClientRequest.class);
        verify(messagingServiceClient).sendSms(captor.capture());
        assertEquals("3001234567", captor.getValue().getPhone());
        assertEquals("Your order is ready", captor.getValue().getMessage());
    }

    @Test
    void sendSms_shouldThrow_whenMessagingServiceIsUnreachable() {
        doThrow(new ResourceAccessException("down")).when(messagingServiceClient).sendSms(any());

        assertThrows(MessagingServiceUnavailableException.class,
                () -> messagingClientAdapter.sendSms("3001234567", "Your order is ready"));
    }

    @Test
    void sendSms_shouldThrow_whenMessagingServiceFails() {
        doThrow(HttpServerErrorException.create(HttpStatus.BAD_GATEWAY, "Bad Gateway", HttpHeaders.EMPTY, null, null))
                .when(messagingServiceClient).sendSms(any());

        assertThrows(MessagingServiceUnavailableException.class,
                () -> messagingClientAdapter.sendSms("3001234567", "Your order is ready"));
    }
}
