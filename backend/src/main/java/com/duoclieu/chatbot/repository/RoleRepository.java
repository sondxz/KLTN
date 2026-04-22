package com.duoclieu.chatbot.repository;

import com.duoclieu.chatbot.entity.Role;
import com.duoclieu.chatbot.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {

    Optional<Role> findByName(RoleName name);
}
