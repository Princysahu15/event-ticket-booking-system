package com.eventbooking.repositories;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.eventbooking.entities.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}