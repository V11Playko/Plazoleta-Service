package com.plazoleta.model.notification.gateways;

public interface ISmsNotificationPort {

    void sendSms(String phone, String message);
}
