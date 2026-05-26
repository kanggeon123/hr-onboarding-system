package org.beaconfire.employee.dto;

import lombok.*;
import org.beaconfire.employee.document.AddressDoc;
import org.beaconfire.employee.document.ContactDoc;
import org.beaconfire.employee.document.PersonalDocumentDoc;
import org.beaconfire.employee.document.VisaStatusDoc;

import java.util.List;

/**
 * Lightweight employee projection specifically for the Housing service.
 * Intentionally separate from EmployeeProfileResponse so that sensitive
 * fields are not exposed and HouseID can be included without affecting
 * other consumers.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EmployeeHousingResponse {

    private String id;
    private Long userId;
    private Long houseId;

    private String firstName;
    private String lastName;
    private String middleName;
    private String preferredName;

    private String email;
    private String cellPhone;
    private String alternatePhone;

    private String gender;
    private String dob;

    private String startDate;
    private String endDate;

    private String driverLicense;
    private String driverLicenseExpiration;

    private List<ContactDoc> contacts;
    private List<AddressDoc> addresses;
    private List<VisaStatusDoc> visaStatuses;
    private List<PersonalDocumentDoc> personalDocuments;
}
