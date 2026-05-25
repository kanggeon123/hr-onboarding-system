package com.beaconfire.hiring.entity;

import jakarta.persistence.*;
import jakarta.persistence.Table;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

// import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "ApplicationWorkFlow")
public class ApplicationWorkFlow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @Column(name = "EmployeeID", columnDefinition = "CHAR(24)", nullable = false)
    private String employeeID;

    // for insert
    @CreationTimestamp
    @Column(name = "CreateDate", nullable = false, updatable = false)
    private LocalDateTime createDate;

    // for update
    @UpdateTimestamp
    @Column(name = "LastModificationDate", nullable = false)
    private LocalDateTime lastModificationDate;

    @Column(name = "Status", length = 50, nullable = false)
    private String status;

    @Column(name = "Comment", columnDefinition = "TEXT")
    private String comment;

    @Column(name = "ApplicationType", length = 100, nullable = false)
    private String applicationType;
}
