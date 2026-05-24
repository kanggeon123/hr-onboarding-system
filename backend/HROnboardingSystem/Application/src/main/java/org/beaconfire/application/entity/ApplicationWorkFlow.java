package org.beaconfire.application.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "application_workflow")
public class ApplicationWorkFlow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "employee_id", length = 100)
    private String employeeId;

    @Column(name = "create_date")
    private LocalDateTime createDate;

    @Column(name = "last_modification_date")
    private LocalDateTime lastModificationDate;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private ApplicationStatus status;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(name = "application_type", length = 100)
    private String applicationType;
}
