package com.kvickly.entity.worker;

import com.kvickly.entity.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "worker_profiles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class WorkerProfile {

    @Id
    @EqualsAndHashCode.Include
    private UUID userId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    @ToString.Exclude
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false, length = 16)
    private WorkerAvailabilityStatus availabilityStatus = WorkerAvailabilityStatus.OFFLINE;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 32)
    private WorkerVerificationStatus verificationStatus = WorkerVerificationStatus.NOT_STARTED;

    @Column(nullable = false, length = 16)
    private String gender;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Column(name = "profile_picture_url", nullable = false, length = 2048)
    private String profilePictureUrl;

    @Column(name = "alternate_mobile_number", length = 10)
    private String alternateMobileNumber;

    @Column(name = "email_id", length = 254)
    private String emailId;

    @Column(length = 500)
    private String bio;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "service_area")
    private String serviceArea;

    @Column(length = 200)
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String state;

    @Column(length = 6)
    private String pincode;

    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal rating = BigDecimal.ZERO;

    @Column(name = "services_completed", nullable = false)
    private Integer servicesCompleted = 0;

    @Column(name = "services_rejected", nullable = false)
    private Integer servicesRejected = 0;

    @Column(name = "services_accepted", nullable = false)
    private Integer servicesAccepted = 0;

    @Column(name = "total_earning", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalEarnings = BigDecimal.ZERO;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
