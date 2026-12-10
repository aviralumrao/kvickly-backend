package com.kvickly.repository.auth;

import com.kvickly.entity.auth.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM RefreshToken r WHERE r.tokenHash = :tokenHash")
    Optional<RefreshToken> lockByHash(@Param("tokenHash") String tokenHash);

    @Modifying
    @Query("UPDATE RefreshToken r SET r.revoked = true WHERE r.familyId = :familyId")
    void revokeFamily(@Param("familyId") UUID familyId);

    @Modifying
    @Query("UPDATE RefreshToken r SET r.revoked = true, r.rotatedAt = :rotatedAt, r.replacedByHash = :replacedByHash "
            + "WHERE r.id = :id AND r.revoked = false")
    int rotate(@Param("id") UUID id, @Param("replacedByHash") String replacedByHash, @Param("rotatedAt") Instant rotatedAt);

    @Modifying
    @Query("UPDATE RefreshToken r SET r.replacedByHash = :replacedByHash WHERE r.id = :id")
    void updateReplacedByHash(@Param("id") UUID id, @Param("replacedByHash") String replacedByHash);

    @Modifying
    @Query("UPDATE RefreshToken r SET r.revoked = true WHERE r.user.id = :userId")
    void revokeUser(@Param("userId") UUID userId);

    @Modifying
    @Query("UPDATE RefreshToken r SET r.revoked = true WHERE r.user.id = :userId AND r.deviceId = :deviceId")
    void revokeDevice(@Param("userId") UUID userId, @Param("deviceId") String deviceId);

    @Modifying
    @Query("UPDATE RefreshToken r SET r.revoked = true WHERE r.tokenHash = :tokenHash AND r.revoked = false")
    int revokeByHash(@Param("tokenHash") String tokenHash);

    @Modifying
    void deleteByExpiresAtBefore(Instant threshold);
}
