package com.plazoleta.model.user.gateways;

import com.plazoleta.model.user.User;

import java.util.Optional;

public interface IUserClientPort {

    Optional<User> findUserById(Long id);
}
