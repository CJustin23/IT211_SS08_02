package com.example.b2_ss08_it211.repository;

import com.example.b2_ss08_it211.entity.ErrorLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ErrorLogRepository extends JpaRepository<ErrorLog, Long> {
}
