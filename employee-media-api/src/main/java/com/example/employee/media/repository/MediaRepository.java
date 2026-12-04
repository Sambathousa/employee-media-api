package com.example.employee.media.repository;

import com.example.employee.media.entity.Media;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MediaRepository extends JpaRepository<Media, Long>, JpaSpecificationExecutor<Media> {
    Optional<Media> findByStoredName(String storedName);
}
