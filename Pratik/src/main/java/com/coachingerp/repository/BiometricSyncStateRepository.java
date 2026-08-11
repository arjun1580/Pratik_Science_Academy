package com.coachingerp.repository;

import com.coachingerp.entity.BiometricSyncState;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BiometricSyncStateRepository extends JpaRepository<BiometricSyncState, Long> {
    Optional<BiometricSyncState> findByStateKey(String stateKey);
}
