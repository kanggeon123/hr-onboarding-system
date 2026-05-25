package org.beaconfire.housingservice.document;

import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Read-only projection of the MongoDB Employee collection.
 * Only maps the fields needed by getMyHouse: resolve UserID -> HouseID.
 */
@Getter
@Document(collection = "Employee")
public class EmployeeDocument {

    /** MongoDB _id (ObjectId as string) */
    @Id
    private String id;

    /** Auth-service user ID; stored as "userId" in MongoDB */
    private String userId;

    /** House ID assigned by HR; matches the MySQL House table PK; null if not yet assigned */
    private String HouseID;
}
