package com.beaconfire.hiring.document;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.List;

@Data
@Document(collection = "Employee")
// Keep field names as-is (PascalCase) to match the MongoDB collection schema
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE
)
public class Employee {
    @Id
    private String ID;
    private String UserID;
    private String FirstName;
    private String LastName;
    private String MiddleName;
    private String PreferedName;
    private String Email;
    private String CellPhone;
    private String AlternatePhone;
    private String Gender;
    private String SSN;
    private Date DOB;
    private Date StartDate;
    private Date EndDate;
    private String DriverLicense;
    private Date DriverLicenseExpiration;
    private String HouseID;
    private List<ContactDoc> Contact;
    private List<AddressDoc> Address;
    private List<VisaStatusDoc> VisaStatus;
    private List<PersonalDocumentDoc> PersonalDocument;
}
