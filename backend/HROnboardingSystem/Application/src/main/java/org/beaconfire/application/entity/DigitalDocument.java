package org.beaconfire.application.entity;

import lombok.Data;
import javax.persistence.*;

@Data
@Entity
@Table(name = "digital_document")
public class DigitalDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 100)
    private String type;

    @Column(name = "is_required")
    private Boolean isRequired;

    @Column(length = 500)
    private String path;

    @Column(length = 500)
    private String description;

    @Column(length = 200)
    private String title;
}