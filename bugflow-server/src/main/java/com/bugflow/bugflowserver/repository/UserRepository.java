package com.bugflow.bugflowserver.repository;

import com.bugflow.bugflowserver.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByUsername(String username);

}