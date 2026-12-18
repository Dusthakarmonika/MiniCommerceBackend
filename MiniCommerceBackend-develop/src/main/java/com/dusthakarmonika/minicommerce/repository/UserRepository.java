package com.dusthakarmonika.minicommerce.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dusthakarmonika.minicommerce.model.Users;

public interface UserRepository extends JpaRepository<Users, Long> {

    Optional<Users> findByEmail(String userEmail);
    Optional<Users> findByUserName(String userName);
    public boolean existsByEmail(String userEmail);
    public boolean existsByUserName(String userName);
}
