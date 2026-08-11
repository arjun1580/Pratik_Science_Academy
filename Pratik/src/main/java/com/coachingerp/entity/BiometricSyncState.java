package com.coachingerp.entity;

import com.coachingerp.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "biometric_sync_state")
public class BiometricSyncState extends BaseEntity {

    @Column(name = "state_key", nullable = false, unique = true, length = 100)
    private String stateKey;

    @Column(name = "state_value", nullable = false)
    private String stateValue;
}
