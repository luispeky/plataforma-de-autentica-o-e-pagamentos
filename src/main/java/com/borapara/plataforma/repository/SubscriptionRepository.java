package com.borapara.plataforma.repository;

import com.borapara.plataforma.domain.Subscription;
import com.borapara.plataforma.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    /** Usada só para checagens internas (status) — não mapeia para DTO. */
    Optional<Subscription> findFirstByUserOrderByCreatedAtDesc(User user);

    /**
     * Lista as assinaturas do usuário com plano e usuário já carregados
     * (JOIN FETCH) — necessário porque o mapeamento para DTO ocorre fora da
     * transação (open-in-view=false).
     */
    @Query("""
            SELECT s FROM Subscription s
            JOIN FETCH s.plan
            JOIN FETCH s.user
            WHERE s.user = :user
            ORDER BY s.createdAt DESC
            """)
    List<Subscription> findByUserWithPlan(@Param("user") User user);

    @Query("""
            SELECT s FROM Subscription s
            JOIN FETCH s.plan
            JOIN FETCH s.user
            WHERE s.externalId = :externalId
            """)
    Optional<Subscription> findByExternalIdWithPlan(@Param("externalId") String externalId);
}
