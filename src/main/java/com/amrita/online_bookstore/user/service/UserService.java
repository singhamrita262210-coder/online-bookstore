
package com.amrita.online_bookstore.user.service;

import com.amrita.online_bookstore.user.dto.UserRegistrationRequest;
import com.amrita.online_bookstore.user.dto.UserResponse;
import com.amrita.online_bookstore.user.dto.LoginRequest;
import com.amrita.online_bookstore.user.dto.AuthResponse;

public interface UserService {

    UserResponse register(UserRegistrationRequest request);

    AuthResponse login(LoginRequest request);
}
