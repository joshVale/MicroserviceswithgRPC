package com.microservices.user.service.impl;

import com.microservices.user.entity.User;
import com.microservices.user.proto.*;
import com.microservices.user.repository.UserRepository;
import com.microservices.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public UserResponse createUser(CreateUserRequest request) {
        try {
            log.info("Creating user with username: {}", request.getUsername());
            
            // Check if user already exists
            if (userRepository.existsByUsername(request.getUsername())) {
                return UserResponse.newBuilder()
                        .setSuccess(false)
                        .setMessage("User with username " + request.getUsername() + " already exists")
                        .build();
            }
            
            if (userRepository.existsByEmail(request.getEmail())) {
                return UserResponse.newBuilder()
                        .setSuccess(false)
                        .setMessage("User with email " + request.getEmail() + " already exists")
                        .build();
            }

            User user = new User();
            user.setUsername(request.getUsername());
            user.setEmail(request.getEmail());
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());

            User savedUser = userRepository.save(user);
            log.info("User created successfully with ID: {}", savedUser.getId());

            return UserResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("User created successfully")
                    .setUser(mapToProtoUser(savedUser))
                    .build();

        } catch (Exception e) {
            log.error("Error creating user: ", e);
            return UserResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error creating user: " + e.getMessage())
                    .build();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUser(GetUserRequest request) {
        try {
            log.info("Getting user with ID: {}", request.getId());
            
            return userRepository.findById(request.getId())
                    .map(user -> UserResponse.newBuilder()
                            .setSuccess(true)
                            .setMessage("User found")
                            .setUser(mapToProtoUser(user))
                            .build())
                    .orElse(UserResponse.newBuilder()
                            .setSuccess(false)
                            .setMessage("User not found with ID: " + request.getId())
                            .build());

        } catch (Exception e) {
            log.error("Error getting user: ", e);
            return UserResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error getting user: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public UserResponse updateUser(UpdateUserRequest request) {
        try {
            log.info("Updating user with ID: {}", request.getId());
            
            return userRepository.findById(request.getId())
                    .map(user -> {
                        user.setUsername(request.getUsername());
                        user.setEmail(request.getEmail());
                        user.setFirstName(request.getFirstName());
                        user.setLastName(request.getLastName());
                        
                        User updatedUser = userRepository.save(user);
                        log.info("User updated successfully with ID: {}", updatedUser.getId());
                        
                        return UserResponse.newBuilder()
                                .setSuccess(true)
                                .setMessage("User updated successfully")
                                .setUser(mapToProtoUser(updatedUser))
                                .build();
                    })
                    .orElse(UserResponse.newBuilder()
                            .setSuccess(false)
                            .setMessage("User not found with ID: " + request.getId())
                            .build());

        } catch (Exception e) {
            log.error("Error updating user: ", e);
            return UserResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error updating user: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public DeleteUserResponse deleteUser(DeleteUserRequest request) {
        try {
            log.info("Deleting user with ID: {}", request.getId());
            
            if (userRepository.existsById(request.getId())) {
                userRepository.deleteById(request.getId());
                log.info("User deleted successfully with ID: {}", request.getId());
                
                return DeleteUserResponse.newBuilder()
                        .setSuccess(true)
                        .setMessage("User deleted successfully")
                        .build();
            } else {
                return DeleteUserResponse.newBuilder()
                        .setSuccess(false)
                        .setMessage("User not found with ID: " + request.getId())
                        .build();
            }

        } catch (Exception e) {
            log.error("Error deleting user: ", e);
            return DeleteUserResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error deleting user: " + e.getMessage())
                    .build();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public GetAllUsersResponse getAllUsers(GetAllUsersRequest request) {
        try {
            log.info("Getting all users with page: {}, size: {}", request.getPage(), request.getSize());
            
            Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
            Page<User> userPage = userRepository.findAll(pageable);
            
            List<com.microservices.user.proto.User> protoUsers = userPage.getContent()
                    .stream()
                    .map(this::mapToProtoUser)
                    .collect(Collectors.toList());
            
            return GetAllUsersResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Users retrieved successfully")
                    .addAllUsers(protoUsers)
                    .setTotalPages(userPage.getTotalPages())
                    .setCurrentPage(request.getPage())
                    .build();

        } catch (Exception e) {
            log.error("Error getting all users: ", e);
            return GetAllUsersResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error getting all users: " + e.getMessage())
                    .build();
        }
    }

    private com.microservices.user.proto.User mapToProtoUser(User user) {
        return com.microservices.user.proto.User.newBuilder()
                .setId(user.getId())
                .setUsername(user.getUsername())
                .setEmail(user.getEmail())
                .setFirstName(user.getFirstName())
                .setLastName(user.getLastName())
                .setCreatedAt(user.getCreatedAt().format(dateTimeFormatter))
                .setUpdatedAt(user.getUpdatedAt().format(dateTimeFormatter))
                .build();
    }
}
