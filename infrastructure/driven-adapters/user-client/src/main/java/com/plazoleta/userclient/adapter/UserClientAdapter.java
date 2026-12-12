package com.plazoleta.userclient.adapter;

import com.plazoleta.model.exception.UserServiceUnavailableException;
import com.plazoleta.model.user.User;
import com.plazoleta.model.user.gateways.IUserClientPort;
import com.plazoleta.userclient.IUserServiceClient;
import com.plazoleta.userclient.dto.UserClientResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserClientAdapter implements IUserClientPort {

    private final IUserServiceClient userServiceClient;

    @Override
    public Optional<User> findUserById(Long id) {
        try {
            UserClientResponse response = userServiceClient.getUserById(id);
            User user = new User(response.getId(), response.getName(), response.getEmail(), response.getRole().getName());
            user.setPhone(response.getPhone());
            return Optional.of(user);
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (ResourceAccessException e) {
            throw new UserServiceUnavailableException();
        }
    }
}
