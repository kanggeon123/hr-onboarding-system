package org.beaconfire.housingservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Landlord")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Landlord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @Column(name = "FirstName", nullable = false, length = 100)
    private String firstName;

    @Column(name = "LastName", nullable = false, length = 100)
    private String lastName;

    @Column(name = "Email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "CellPhone", length = 20)
    private String cellPhone;
}