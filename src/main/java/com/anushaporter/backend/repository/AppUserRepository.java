package com.anushaporter.backend.repository;

import com.anushaporter.backend.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findFirstByEmailIgnoreCaseOrderByIdDesc(String email);
    Optional<AppUser> findByEmailIgnoreCase(String email);

    default Optional<AppUser> findFirstByEmailOrderByIdDesc(String email) {
        return email == null ? Optional.empty() : findFirstByEmailIgnoreCaseOrderByIdDesc(email);
    }

    default Optional<AppUser> findByEmail(String email) {
        return email == null ? Optional.empty() : findByEmailIgnoreCase(email);
    }

    Optional<AppUser> findFirstByPhoneOrderByIdDesc(String phone);
    Optional<AppUser> findByPhone(String phone);
    Optional<AppUser> findFirstByOtpOrderByIdDesc(String otp);
    Optional<AppUser> findFirstByFcmToken(String fcmToken);
    boolean existsByPhone(String phone);
    List<AppUser> findByRoleIgnoreCase(String role);
}
