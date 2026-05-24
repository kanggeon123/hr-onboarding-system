package org.beaconfire.auth.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "RegistrationToken")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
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

    @Column(name = "CreateBy", nullable = false)
    private Integer createBy;
}
