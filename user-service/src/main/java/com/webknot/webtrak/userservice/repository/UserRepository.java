package com.webknot.webtrak.userservice.repository;

import com.webknot.webtrak.userservice.entity.User;
import com.webknot.webtrak.userservice.entity.UserStatus;
import com.webknot.webtrak.userservice.entity.UserType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmailAndDeletedFalse(String email);

    Optional<User> findByEmployeeIdAndDeletedFalse(String employeeId);

    boolean existsByEmailAndDeletedFalse(String email);

    boolean existsByEmployeeIdAndDeletedFalse(String employeeId);

    @Query("SELECT u FROM User u WHERE u.deleted = false " +
            "AND (:search IS NULL OR :search = '' OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(u.employeeId) LIKE LOWER(CONCAT('%', :search, '%'))) " +
            "AND (:userType IS NULL OR u.userType = :userType) " +
            "AND (:status IS NULL OR u.status = :status)")
    Page<User> findAllFiltered(@Param("search") String search,
                               @Param("userType") UserType userType,
                               @Param("status") UserStatus status,
                               Pageable pageable);
}
