package com.tawfik.marketplace.user.controller;

import com.tawfik.marketplace.exception.InvalidSortFieldException;
import com.tawfik.marketplace.user.dto.CreateUserRequest;
import com.tawfik.marketplace.user.dto.UpdateUserRequest;
import com.tawfik.marketplace.user.dto.UserResponse;
import com.tawfik.marketplace.user.entity.User;
import com.tawfik.marketplace.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;


@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {

        User savedUser = userService.createUser(request);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getEmail()
        );
    }




    @GetMapping
    public ResponseEntity<Page<UserResponse>> getAllUsers(
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String email,
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                userService.getAllUsers(
                        firstName,
                        lastName,
                        email,
                        pageable
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id){
        return ResponseEntity.ok((userService.getUserById(id)));
    }


    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {

        return ResponseEntity.ok(
                userService.updateUser(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(
            @PathVariable Long id) {

        userService.deleteUser(id);

        Map<String, String> response = new HashMap<>();
        response.put("message",
                "User with ID " + id + " has been successfully deleted.");

        return ResponseEntity.ok(response);
    }

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("id", "firstName", "lastName", "email");

    @GetMapping("/search")
    public ResponseEntity<Page<UserResponse>> searchUsers(
            @RequestParam String keyword,
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                userService.searchUsers(keyword, pageable)
        );
    }


}
