package com.microservices.user.service;

import com.microservices.user.entity.User;
import com.microservices.user.proto.CreateUserRequest;
import com.microservices.user.proto.GetUserRequest;
import com.microservices.user.proto.UpdateUserRequest;
import com.microservices.user.proto.DeleteUserRequest;
import com.microservices.user.proto.GetAllUsersRequest;
import com.microservices.user.proto.UserResponse;
import com.microservices.user.proto.DeleteUserResponse;
import com.microservices.user.proto.GetAllUsersResponse;

public interface UserService {
    UserResponse createUser(CreateUserRequest request);
    UserResponse getUser(GetUserRequest request);
    UserResponse updateUser(UpdateUserRequest request);
    DeleteUserResponse deleteUser(DeleteUserRequest request);
    GetAllUsersResponse getAllUsers(GetAllUsersRequest request);
}
