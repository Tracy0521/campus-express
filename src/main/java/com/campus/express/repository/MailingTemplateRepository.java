package com.campus.express.repository;

import com.campus.express.entity.MailingTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MailingTemplateRepository extends JpaRepository<MailingTemplate, Long> {

    List<MailingTemplate> findByUserIdOrderByCreatedAtDesc(Long userId);
}
