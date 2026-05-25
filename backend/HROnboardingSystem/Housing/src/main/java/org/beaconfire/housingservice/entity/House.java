package org.beaconfire.housingservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "House")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class House {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "LandlordID", nullable = false)
    private Landlord landlord;

    @Column(name = "Address", nullable = false, length = 500)
    private String address;

    @Column(name = "MaxOccupant", nullable = false)
    private Integer maxOccupant;
}