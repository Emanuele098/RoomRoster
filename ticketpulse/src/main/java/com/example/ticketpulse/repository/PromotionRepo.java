package com.example.ticketpulse.repository;

import com.example.ticketpulse.model.entity.Promotion;
import com.example.ticketpulse.model.entity.PromotionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PromotionRepo extends JpaRepository<Promotion,Long> {

    Optional<Promotion> findByToken(String token);

    List<Promotion> findByUserId (Long userId);

    List<Promotion> findByStatus(PromotionStatus status);

    boolean existsByUserIdAndStatus(Long userId, PromotionStatus status);
}
