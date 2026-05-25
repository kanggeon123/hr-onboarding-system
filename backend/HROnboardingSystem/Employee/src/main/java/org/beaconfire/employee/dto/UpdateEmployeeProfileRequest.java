package org.beaconfire.employee.dto;

import lombok.Data;
import org.beaconfire.employee.document.AddressDoc;
import org.beaconfire.employee.document.ContactDoc;
import org.beaconfire.employee.document.VisaStatusDoc;

import java.util.Date;
import java.util.List;

@Data
public class UpdateEmployeeProfileRequest {

    private String firstName;
    private String lastName;
    private String middleName;
    private String preferredName;

    private String email;
    private String cellPhone;
    private String alternatePhone;

    private String gender;

    private Date dateOfBirth;
    private Date startDate;
    private Date endDate;

    private String driverLicense;
    private Date   driverLicenseExpiration;

    private String houseId;

    private List<ContactDoc>    contacts;
    private List<AddressDoc>    addresses;
    private List<VisaStatusDoc> visaStatuses;
}
