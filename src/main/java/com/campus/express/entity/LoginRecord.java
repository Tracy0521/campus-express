package com.campus.express.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "login_records")
public class LoginRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "login_time")
    private LocalDateTime loginTime;

    @Column(name = "login_date")
    private LocalDate loginDate;

    @PrePersist
    public void prePersist() {
        loginTime = LocalDateTime.now();
        loginDate = LocalDate.now();
    }
}
