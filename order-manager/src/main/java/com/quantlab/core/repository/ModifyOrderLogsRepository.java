package com.quantlab.core.repository;

import com.quantlab.core.model.ModifyOrderLogs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ModifyOrderLogsRepository extends JpaRepository<ModifyOrderLogs, Long> {

}