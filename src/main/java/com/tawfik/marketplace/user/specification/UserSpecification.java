package com.tawfik.marketplace.user.specification;

import com.tawfik.marketplace.user.entity.User;
import org.springframework.data.jpa.domain.Specification;

public final class UserSpecification {

    private UserSpecification() {
    }


    public static Specification<User> hasFirstName(String firstName) {
        if (firstName == null || firstName.isBlank()) {
            return Specification.unrestricted();
        }

        String normalizedFirstName = firstName.trim().toLowerCase();

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("firstName")),
                        normalizedFirstName
                );
    }

    public static Specification<User> hasLastName(String lastName) {
        if (lastName == null || lastName.isBlank()) {
            return Specification.unrestricted();
        }

        String normalizedLastName = lastName.trim().toLowerCase();

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("lastName")),
                        normalizedLastName
                );
    }

    public static Specification<User> hasEmail(String email) {
        if (email == null || email.isBlank()) {
            return Specification.unrestricted();
        }

        String normalizedEmail = email.trim().toLowerCase();

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("email")),
                        normalizedEmail
                );
    }


}