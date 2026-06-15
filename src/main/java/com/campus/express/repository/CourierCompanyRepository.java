package com.campus.express.repository;

import com.campus.express.entity.CourierCompany;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CourierCompanyRepository extends JpaRepository<CourierCompany, Long> {

    Optional<CourierCompany> findByName(String name);
}
