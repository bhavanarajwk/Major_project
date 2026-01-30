package com.webknot.webtrak.auth.repository;

import com.webknot.webtrak.auth.entity.AuthUser;
import com.webknot.webtrak.auth.entity.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AuthUserRepository extends JpaRepository<AuthUser, UUID> {

    Optional<AuthUser> findByEmailAndDeletedFalse(String email);

    Optional<AuthUser> findByEmployeeIdAndDeletedFalse(String employeeId);

    boolean existsByEmailAndDeletedFalse(String email);

    boolean existsByEmployeeIdAndDeletedFalse(String employeeId);
}
