package org.beaconfire.housingservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Facility")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Facility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "HouseID", nullable = false)
    private House house;

    @Column(name = "Type", nullable = false, length = 100)
    private String type;

    @Column(name = "Description", columnDefinition = "TEXT")
    private String description;

    @Builder.Default
    @Column(name = "Quantity", nullable = false)
    private Integer quantity = 1;
}