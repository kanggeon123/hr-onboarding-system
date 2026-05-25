package org.beaconfire.application.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "application_workflow")
public class ApplicationWorkFlow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "EmployeeID", length = 100, nullable = false)
    private String employeeId;

    @CreationTimestamp
    @Column(name = "CreateDate", nullable = false, updatable = false)
    private LocalDateTime createDate;

    @UpdateTimestamp
    @Column(name = "LastModificationDate", nullable = false)
    private LocalDateTime lastModificationDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "Status", length = 50, nullable = false)
    private ApplicationStatus status;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(name = "ApplicationType", length = 100, nullable = false)
    private String applicationType;
}
