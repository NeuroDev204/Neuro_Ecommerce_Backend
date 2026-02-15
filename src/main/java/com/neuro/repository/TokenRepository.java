package com.neuro.repository;

import com.neuro.entity.InvalidateToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenRepository extends JpaRepository<InvalidateToken, String> {
}
