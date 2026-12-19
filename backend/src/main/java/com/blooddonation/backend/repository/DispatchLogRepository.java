package com.blooddonation.backend.repository;

import com.blooddonation.backend.model.DispatchLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DispatchLogRepository
        extends JpaRepository<DispatchLog, Long> {

    List<DispatchLog> findByRequestId(Long requestId);
}
