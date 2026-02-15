package com.neuro.repository;

import com.neuro.entity.Log;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Repository
public interface LogRepository extends JpaRepository<Log, String> {
    @Transactional
    @Modifying
    @Query("DELETE FROM Log l WHERE l.timestamp < :threshold")
    void deleteLogsOlderThan(@Param("threshold") LocalDateTime threshold);
}
