package com.neuro.repository;


import com.neuro.entity.User;
import com.neuro.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    User findByGoogleId(String googleId);

    Boolean existsUserByPhoneNumber(String phoneNumber);

    Optional<User> findUserByPhoneNumber(String phoneNumber);

    Optional<User> findByEmail(String email);

    Boolean existsByEmail(String email);

    List<User> findByUserStatus(UserStatus status);

    List<User> findByUserNameContainingIgnoreCase(String name);

    Optional<User> findByEmailAndUserStatus(String email, UserStatus status);

    Optional<User> findByPhoneNumberAndUserStatus(String phoneNumber, UserStatus status);

    Optional<User> findByUserName(String name);

    List<User> findByNameContainingIgnoreCaseAndUserStatus(String name, UserStatus status);

    List<User> findByUserNameContainingIgnoreCaseAndUserStatus(String userName, UserStatus status);

    long countByUserStatus(UserStatus status);

    @Query("""
                SELECT COUNT(u) FROM User u
                WHERE u.createdAt BETWEEN :start AND :end
            """)
    long countNewUsers(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

}
