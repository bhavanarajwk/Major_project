package com.webknot.webtrak.projectservice.repository;

import com.webknot.webtrak.projectservice.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {

    Optional<Project> findByProjectCodeAndDeletedFalse(String projectCode);

    boolean existsByProjectCodeAndDeletedFalse(String projectCode);

    boolean existsByProjectNameAndDeletedFalse(String projectName);

    @Query("SELECT p FROM Project p WHERE p.deleted = false " +
            "AND (:search IS NULL OR :search = '' OR LOWER(p.projectCode) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(p.projectName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Project> findAllBySearch(@Param("search") String search, Pageable pageable);
}
