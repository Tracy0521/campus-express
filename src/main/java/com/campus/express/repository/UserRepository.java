package com.campus.express.repository;

import com.campus.express.entity.User;
import com.campus.express.enums.UserIdentity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByPhone(String phone);

    Optional<User> findByStudentEmployeeId(String studentEmployeeId);

    boolean existsByPhone(String phone);

    boolean existsByStudentEmployeeId(String studentEmployeeId);

    long countByIdentity(UserIdentity identity);
}
