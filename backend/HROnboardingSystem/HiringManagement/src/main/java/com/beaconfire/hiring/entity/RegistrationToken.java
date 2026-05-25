package com.beaconfire.hiring.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Maps to the RegistrationToken table in MySQL.
 *
 * CREATE TABLE RegistrationToken (
 *   ID             INT AUTO_INCREMENT PRIMARY KEY,
 *   Token          VARCHAR(512)  NOT NULL UNIQUE,
 *   Email          VARCHAR(255)  NOT NULL,
 *   ExpirationDate DATETIME      NOT NULL,
 *   CreateBy       INT           NOT NULL,
 *   CONSTRAINT fk_regtoken_user FOREIGN KEY (CreateBy) REFERENCES User(ID)
 * );
 */
@Entity
@Table(name = "RegistrationToken")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @Column(name = "Token", nullable = false, unique = true, length = 512)
    private String token;

    @Column(name = "Email", nullable = false, length = 255)
    private String email;

    @Column(name = "ExpirationDate", nullable = false)
    private LocalDateTime expirationDate;

    /** FK to User(ID) — the HR user who created this token. */
    @Column(name = "CreateBy", nullable = false)
    private Integer createBy;
}
