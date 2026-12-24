package com.kvickly.entity.worker;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "worker_verifications")
@Data
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class WorkerVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Column(name = "worker_id", nullable = false)
    private UUID workerId;

    @Column(nullable = false, length = 32)
    private String provider;

    @Column(name = "provider_request_id", nullable = false, unique = true)
    private UUID providerRequestId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private VerificationAttemptStatus status;

    @Column(name = "consented_scopes", length = 64)
    private String consentedScopes;

    @Column(name = "verified_name", length = 128)
    private String verifiedName;

    @Column(name = "verified_dob")
    private LocalDate verifiedDob;

    @Column(name = "verified_gender", length = 16)
    private String verifiedGender;

    @Column(name = "masked_aadhaar", length = 32)
    private String maskedAadhaar;

    @Column(name = "signature_verified")
    private Boolean signatureVerified;

    @Column(name = "rejection_reason", length = 255)
    private String rejectionReason;

    @Column(name = "valid_upto", nullable = false)
    private Instant validUpto;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Version
    @Column(nullable = false)
    private Long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
