package com.habitstep.repository;

import com.habitstep.entity.PushDevice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PushDeviceRepository extends JpaRepository<PushDevice,Long> {
    Optional<PushDevice> findByEndpoint(String endpoint);
    long countByUserId(Integer userId);
}
