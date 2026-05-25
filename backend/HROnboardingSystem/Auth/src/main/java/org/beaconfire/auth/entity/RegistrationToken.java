package org.beaconfire.auth.entity;

import lombok.*;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "RegistrationToken")
@Getter
@Setter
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

    // @Column(name = "CreateDate", nullable = false)
    // private LocalDateTime createDate;

    // @PrePersist
    // public void prePersist() {
    //     if (createDate == null) {
    //         createDate = LocalDateTime.now();
    //     }
    // }
}
