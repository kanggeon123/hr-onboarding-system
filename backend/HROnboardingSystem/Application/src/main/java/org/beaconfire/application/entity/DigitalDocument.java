package org.beaconfire.application.entity;

import lombok.Data;

import javax.persistence.*;

@Data
@Entity
@Table(name = "DigitalDocument")
public class DigitalDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @Column(name = "Type", length = 100, nullable = false)
    private String type;

    @Column(name = "isRequired", nullable = false)
    private Boolean isRequired;

    @Column(name = "Path", length = 500, nullable = false)
    private String path;

    @Column(name = "Description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "Title", length = 255, nullable = false)
    private String title;
}
