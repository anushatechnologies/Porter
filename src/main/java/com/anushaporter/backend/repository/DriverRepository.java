package com.anushaporter.backend.repository;

import com.anushaporter.backend.model.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {
    Optional<Driver> findByEmailIgnoreCase(String email);

    default Optional<Driver> findByEmail(String email) {
        return email == null ? Optional.empty() : findByEmailIgnoreCase(email);
    }

    Optional<Driver> findFirstByEmailIgnoreCaseOrderByIdDesc(String email);
    Optional<Driver> findByPhone(String phone);
    Optional<Driver> findFirstByPhoneOrderByIdDesc(String phone);
    java.util.List<Driver> findAllByPhone(String phone);
    Optional<Driver> findFirstByFcmToken(String fcmToken);
    java.util.List<Driver> findAllByFcmToken(String fcmToken);
}
