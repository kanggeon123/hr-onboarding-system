package org.beaconfire.housingservice.document;

import lombok.Data;
import org.beaconfire.housingservice.document.AddressDoc;
import org.beaconfire.housingservice.document.ContactDoc;
import org.beaconfire.housingservice.document.PersonalDocumentDoc;
import org.beaconfire.housingservice.document.VisaStatusDoc;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Date;
import java.util.List;

@Data
@Document(collection = "Employee")
public class Employee {

    @Id
    private String id;

    @Field("UserID")
    private String userId;

    @Field("FirstName")
    private String firstName;

    @Field("LastName")
    private String lastName;

    @Field("MiddleName")
    private String middleName;

    @Field("PreferredName")
    private String preferredName;

    @Field("Email")
    private String email;

    @Field("CellPhone")
    private String cellPhone;

    @Field("AlternatePhone")
    private String alternatePhone;

    @Field("Gender")
    private String gender;

    @Field("SSN")
    private String ssn;

    @Field("DOB")
    private Date dob;

    @Field("StartDate")
    private Date startDate;

    @Field("EndDate")
    private Date endDate;

    @Field("DriverLicense")
    private String driverLicense;

    @Field("DriverLicenseExpiration")
    private Date driverLicenseExpiration;

    @Field("HouseID")
    private String houseId;

    @Field("Contact")
    private List<ContactDoc> contact;

    @Field("Address")
    private List<AddressDoc> address;

    @Field("VisaStatus")
    private List<VisaStatusDoc> visaStatus;

    @Field("PersonalDocument")
    private List<PersonalDocumentDoc> personalDocument;
}