package com.tawfik.marketplace.user.repository;

import com.tawfik.marketplace.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;


// Repository personal assistant
public interface UserRepository
        extends JpaRepository<User, Long>,
        JpaSpecificationExecutor<User> {


    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);
    Page<User> findByFirstNameIgnoreCase(
            String firstName,
            Pageable pageable
    );
    Page<User> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String firstName,
            String lastName,
            String email,
            Pageable pageable
    );

}