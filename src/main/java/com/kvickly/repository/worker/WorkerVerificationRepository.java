package com.kvickly.repository.worker;

import com.kvickly.entity.worker.WorkerVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkerVerificationRepository extends JpaRepository<WorkerVerification, UUID> {

    Optional<WorkerVerification> findByIdAndWorkerId(UUID id, UUID workerId);

    Optional<WorkerVerification> findTopByWorkerIdOrderByCreatedAtDesc(UUID workerId);

    Optional<WorkerVerification> findByProviderRequestId(UUID providerRequestId);
}
