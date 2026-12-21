package com.anushaporter.backend.repository;

import com.anushaporter.backend.model.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {
    Optional<Coupon> findByCodeIgnoreCase(String code);

    default Optional<Coupon> findByCode(String code) {
        return code == null ? Optional.empty() : findByCodeIgnoreCase(code);
    }
}
