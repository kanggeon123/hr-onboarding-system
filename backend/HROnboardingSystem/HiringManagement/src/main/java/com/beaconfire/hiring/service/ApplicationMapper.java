package com.beaconfire.hiring.service;

import com.beaconfire.hiring.document.AddressDoc;
import com.beaconfire.hiring.document.Employee;
import com.beaconfire.hiring.document.PersonalDocumentDoc;
import com.beaconfire.hiring.document.VisaStatusDoc;
import com.beaconfire.hiring.dto.ApplicationDetailResponse;
import com.beaconfire.hiring.dto.ApplicationDocumentResponse;
import com.beaconfire.hiring.dto.ApplicationSummaryResponse;
import com.beaconfire.hiring.entity.ApplicationWorkFlow;
import com.beaconfire.hiring.enums.ApplicationStatus;
import com.beaconfire.hiring.enums.ApplicationType;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Converts domain objects (ApplicationWorkFlow + Employee) into DTO responses.
 */
@Component
public class ApplicationMapper {

    // -----------------------------------------------------------------------
    // Summary (list view)
    // -----------------------------------------------------------------------

    public ApplicationSummaryResponse toSummary(ApplicationWorkFlow app, Employee emp) {
        String fullName = buildFullName(emp.getFirstName(), emp.getLastName());
        return new ApplicationSummaryResponse(
                String.valueOf(app.getId()),
                fullName,
                emp.getEmail(),
                parseApplicationType(app.getApplicationType()),
                parseApplicationStatus(app.getStatus()),
                app.getLastModificationDate()
        );
    }

    // -----------------------------------------------------------------------
    // Detail (single application view)
    // -----------------------------------------------------------------------

    public ApplicationDetailResponse toDetail(ApplicationWorkFlow app, Employee emp) {
        // Active visa status
        VisaStatusDoc activeVisa = findActiveVisa(emp);

        // First address
        AddressDoc primaryAddress = Optional.ofNullable(emp.getAddress())
                .flatMap(list -> list.stream().findFirst())
                .orElse(null);

        // Personal documents
        List<ApplicationDocumentResponse> docs = Optional.ofNullable(emp.getPersonalDocument())
                .orElse(Collections.emptyList())
                .stream()
                .map(this::toDocumentResponse)
                .collect(Collectors.toList());

        return new ApplicationDetailResponse(
                String.valueOf(app.getId()),
                parseLong(emp.getUserId()),
                buildFullName(emp.getFirstName(), emp.getLastName()),
                emp.getFirstName(),
                emp.getLastName(),
                emp.getMiddleName(),
                emp.getPreferredName(),
                emp.getEmail(),
                emp.getCellPhone(),
                emp.getAlternatePhone(),
                ssnLastFour(emp.getSsn()),
                toLocalDate(emp.getDob()),
                emp.getGender(),
                activeVisa != null ? activeVisa.getVisaType() : null,
                activeVisa != null ? toLocalDate(activeVisa.getStartDate()) : null,
                activeVisa != null ? toLocalDate(activeVisa.getEndDate()) : null,
                formatAddress(primaryAddress),
                parseApplicationStatus(app.getStatus()),
                parseApplicationType(app.getApplicationType()),
                app.getComment(),
                app.getCreateDate(),
                app.getLastModificationDate(),
                docs
        );
    }

    // -----------------------------------------------------------------------
    // Document
    // -----------------------------------------------------------------------

    public ApplicationDocumentResponse toDocumentResponse(PersonalDocumentDoc doc) {
        return new ApplicationDocumentResponse(
                doc.getId(),
                doc.getTitle(),
                doc.getPath(),
                false,                        // 'required' is not stored in PersonalDocumentDoc
                doc.getComment(),
                toLocalDateTime(doc.getCreateDate())
        );
    }

    // -----------------------------------------------------------------------
    // Private helpers
    // -----------------------------------------------------------------------

    private String buildFullName(String firstName, String lastName) {
        String fn = firstName != null ? firstName : "";
        String ln = lastName  != null ? lastName  : "";
        return (fn + " " + ln).trim();
    }

    private VisaStatusDoc findActiveVisa(Employee emp) {
        return Optional.ofNullable(emp.getVisaStatus())
                .flatMap(list -> list.stream()
                        .filter(v -> Boolean.TRUE.equals(v.getActiveFlag()))
                        .findFirst())
                .orElse(null);
    }

    private String formatAddress(AddressDoc addr) {
        if (addr == null) return null;
        StringBuilder sb = new StringBuilder();
        if (addr.getAddressLine1() != null) sb.append(addr.getAddressLine1());
        if (addr.getAddressLine2() != null && !addr.getAddressLine2().isBlank())
            sb.append(", ").append(addr.getAddressLine2());
        if (addr.getCity()    != null) sb.append(", ").append(addr.getCity());
        if (addr.getState()   != null) sb.append(", ").append(addr.getState());
        if (addr.getZipCode() != null) sb.append(" ").append(addr.getZipCode());
        return sb.toString().trim();
    }

    private String ssnLastFour(String ssn) {
        if (ssn == null || ssn.length() < 4) return null;
        return ssn.substring(ssn.length() - 4);
    }

    private LocalDate toLocalDate(Date date) {
        if (date == null) return null;
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private LocalDateTime toLocalDateTime(Date date) {
        if (date == null) return null;
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    private Long parseLong(String value) {
        if (value == null) return null;
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private ApplicationStatus parseApplicationStatus(String status) {
        if (status == null) return null;
        try {
            return ApplicationStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private ApplicationType parseApplicationType(String type) {
        if (type == null) return null;
        try {
            return ApplicationType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
