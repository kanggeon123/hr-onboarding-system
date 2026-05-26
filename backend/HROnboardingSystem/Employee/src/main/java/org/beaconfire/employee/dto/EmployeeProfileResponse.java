package org.beaconfire.employee.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.beaconfire.employee.document.AddressDoc;
import org.beaconfire.employee.document.ContactDoc;
import org.beaconfire.employee.document.PersonalDocumentDoc;
import org.beaconfire.employee.document.VisaStatusDoc;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeProfileResponse {

    private String id;
    private String userId;

    private String firstName;
    private String lastName;
    private String middleName;
    private String preferredName;

    private String email;
    private String cellPhone;
    private String alternatePhone;

    private String gender;
    private String ssnLastFour;

    private Date dateOfBirth;
    private Date employmentStartDate;
    private Date employmentEndDate;

    private String driverLicense;
    private Date driverLicenseExpiration;

    private String houseId;
    private String activeVisaType;

    private List<ContactDoc>   contacts;
    private List<AddressDoc>   addresses;
    private List<VisaStatusDoc> visaStatuses;
    private List<PersonalDocumentDoc> personalDocument;
}
