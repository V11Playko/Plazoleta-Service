package com.plazoleta.messagingclient;

import com.plazoleta.messagingclient.dto.SmsClientRequest;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange("/api/v1/messages")
public interface IMessagingServiceClient {

    @PostExchange("/sms")
    void sendSms(@RequestBody SmsClientRequest request);
}
