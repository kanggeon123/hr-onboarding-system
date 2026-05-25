package com.beaconfire.hiring.entity;

import com.beaconfire.hiring.enums.ApplicationStatus;
import com.beaconfire.hiring.enums.ApplicationType;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "Employee")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingApplication {
    @Id
    private String id;

    @Field("UserID")
    private Long userId;

    @Field("FirstName")
    private String firstName;

    @Field("LastName")
    private String lastName;

    @Field("MiddleName")
    private String middleName;

    @Field("PreferedName")
    private String preferredName;

    @Field("Email")
    private String email;

    @Field("CellPhone")
    private String cellPhone;

    @Field("AlternatePhone")
    private String workPhone;

    @Field("SSN")
    private String ssn;

    @Field("DOB")
    private LocalDate dateOfBirth;

    @Field("Gender")
    private String gender;

    @Field("VisaStatus")
    @Builder.Default
    private List<VisaStatus> visaStatuses = new ArrayList<>();

    @Field("Address")
    @Builder.Default
    private List<Address> addresses = new ArrayList<>();

    @Field("Status")
    private ApplicationStatus status;

    @Field("ApplicationType")
    private ApplicationType applicationType;

    @Field("HRComment")
    private String hrComment;

    @Field("CreateDate")
    private LocalDateTime createdAt;

    @Field("LastModificationDate")
    private LocalDateTime lastModificationDate;

    @Field("PersonalDocument")
    @Builder.Default
    private List<ApplicationDocument> documents = new ArrayList<>();

    public ApplicationStatus getEffectiveStatus() {
        return status == null ? ApplicationStatus.OPEN : status;
    }

    public ApplicationType getEffectiveApplicationType() {
        return applicationType == null ? ApplicationType.ONBOARDING : applicationType;
    }

    public LocalDateTime getEffectiveLastModificationDate() {
        if (lastModificationDate != null) {
            return lastModificationDate;
        }
        if (createdAt != null) {
            return createdAt;
        }
        return LocalDateTime.now();
    }

    public LocalDateTime getEffectiveCreatedAt() {
        return createdAt == null ? getEffectiveLastModificationDate() : createdAt;
    }

    public String getLegalFullName() {
        return String.join(" ",
                        firstName == null ? "" : firstName,
                        middleName == null || middleName.isBlank() ? "" : middleName,
                        lastName == null ? "" : lastName)
                .replaceAll("\\s+", " ")
                .trim();
    }

    public String getSsnLastFour() {
        if (ssn == null || ssn.isBlank()) {
            return null;
        }
        String digits = ssn.replaceAll("\\D", "");
        if (digits.length() >= 4) {
            return digits.substring(digits.length() - 4);
        }
        return ssn.length() <= 4 ? ssn : ssn.substring(ssn.length() - 4);
    }

    public String getWorkAuthorization() {
        return getActiveVisaStatus() == null ? null : getActiveVisaStatus().getVisaType();
    }

    public LocalDate getAuthorizationStartDate() {
        return getActiveVisaStatus() == null ? null : getActiveVisaStatus().getStartDate();
    }

    public LocalDate getAuthorizationEndDate() {
        return getActiveVisaStatus() == null ? null : getActiveVisaStatus().getEndDate();
    }

    public String getCurrentAddress() {
        if (addresses == null || addresses.isEmpty()) {
            return null;
        }
        Address address = addresses.get(0);
        return String.join(" ",
                        safe(address.getAddressLine1()),
                        safe(address.getAddressLine2()),
                        safe(address.getCity()),
                        safe(address.getState()),
                        safe(address.getZipCode()))
                .replaceAll("\\s+", " ")
                .trim();
    }

    private VisaStatus getActiveVisaStatus() {
        if (visaStatuses == null || visaStatuses.isEmpty()) {
            return null;
        }
        return visaStatuses.stream()
                .filter(v -> Boolean.TRUE.equals(v.getActiveFlag()))
                .findFirst()
                .orElse(visaStatuses.get(0));
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class VisaStatus {
        @Field("ID")
        private String id;

        @Field("VisaType")
        private String visaType;

        @Field("ActiveFlag")
        private Boolean activeFlag;

        @Field("StartDate")
        private LocalDate startDate;

        @Field("EndDate")
        private LocalDate endDate;

        @Field("LastModificationDate")
        private LocalDateTime lastModificationDate;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Address {
        @Field("ID")
        private String id;

        @Field("AddressLine1")
        private String addressLine1;

        @Field("AddressLine2")
        private String addressLine2;

        @Field("City")
        private String city;

        @Field("State")
        private String state;

        @Field("ZipCode")
        private String zipCode;
    }
}
