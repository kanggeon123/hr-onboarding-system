package org.beaconfire.employee.document;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.Data;
import org.beaconfire.employee.document.VisaStatusDoc;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Date;
import java.util.List;


@Data
// Keep UserID be UserID, not userId-> for mongoDB document
@Document(collection = "Employee")
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE
)

public class Employee {
    @Id
    @Field("ID")
    private String Id;
    @Field("UserID")
    private String UserId;
    private String FirstName;
    private String LastName;
    private String MiddleName;
    private String PreferredName;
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
    @Field("HouseID")
    private String houseId;
    private List<ContactDoc> Contact;
    private List<AddressDoc> Address;
    private List<VisaStatusDoc> VisaStatus;
    private List<PersonalDocumentDoc> PersonalDocument;
}
