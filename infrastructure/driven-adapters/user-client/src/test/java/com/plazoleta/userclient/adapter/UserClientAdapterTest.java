package com.plazoleta.userclient.adapter;

import com.plazoleta.model.user.User;
import com.plazoleta.userclient.IUserServiceClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserClientAdapterTest {

    @Mock
    private IUserServiceClient userServiceClient;

    @InjectMocks
    private UserClientAdapter userClientAdapter;

    @Test
    void findUserById_shouldReturnEmpty_whenUserServiceReturns404() {
        when(userServiceClient.getUserById(99L)).thenThrow(
                HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", HttpHeaders.EMPTY, null, null));

        Optional<User> result = userClientAdapter.findUserById(99L);

        assertTrue(result.isEmpty());
    }
}