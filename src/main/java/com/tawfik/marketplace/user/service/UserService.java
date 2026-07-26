package com.tawfik.marketplace.user.service;

import com.tawfik.marketplace.exception.EmailAlreadyExistsException;
import com.tawfik.marketplace.exception.UserNotFoundException;
import com.tawfik.marketplace.user.dto.CreateUserRequest;
import com.tawfik.marketplace.user.dto.UpdateUserRequest;
import com.tawfik.marketplace.user.dto.UserResponse;
import com.tawfik.marketplace.user.entity.User;
import com.tawfik.marketplace.user.repository.UserRepository;
import com.tawfik.marketplace.user.specification.UserSpecification;
import org.springframework.data.domain.Page;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(CreateUserRequest request) {

        if (userRepository.existsByEmail(request.getEmail())){
            throw new EmailAlreadyExistsException(("A User with this email already Exists"));
        }

        User user = new User();

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());

        return userRepository.save(user);
    }

    public Page<UserResponse> getAllUsers(
            String firstName,
            String lastName,
            String email,
            Pageable pageable
    ) {
        Specification<User> specification = Specification.<User>unrestricted()
                .and(UserSpecification.hasFirstName(firstName))
                .and(UserSpecification.hasLastName(lastName))
                .and(UserSpecification.hasEmail(email));

        return userRepository.findAll(specification, pageable)
                .map(this::mapToResponse);
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        return mapToResponse(user);
    }


    private UserResponse mapToResponse(User user) {
        UserResponse response = new UserResponse();

        response.setId(user.getId());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());

        return response;
    }

    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        userRepository.findByEmail(request.getEmail())
                .filter(existingUser -> !existingUser.getId().equals(id))
                .ifPresent(existingUser -> {
                    throw new EmailAlreadyExistsException(
                            "A user with this email already exists"
                    );
                });

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());

        User updatedUser = userRepository.save(user);

        return mapToResponse(updatedUser);
    }

    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        userRepository.delete(user);
    }

    public Page<UserResponse> searchUsers(String keyword, Pageable pageable) {
        if (keyword == null || keyword.isBlank()) {
            return Page.empty(pageable);
        }

        String cleanedKeyword = keyword.trim();
        Page<User> users =
                userRepository
                        .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                                cleanedKeyword,
                                cleanedKeyword,
                                cleanedKeyword,
                                pageable
                        );

        return users.map(this::mapToResponse);
    }


}