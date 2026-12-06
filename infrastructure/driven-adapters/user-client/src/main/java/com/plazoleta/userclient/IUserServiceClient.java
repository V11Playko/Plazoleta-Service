package com.plazoleta.userclient;

import com.plazoleta.userclient.dto.UserClientResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange("/api/v1/users")
public interface IUserServiceClient {

    @GetExchange("/{id}")
    UserClientResponse getUserById(@PathVariable("id") Long id);
}
