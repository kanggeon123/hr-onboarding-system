CREATE DATABASE IF NOT EXISTS t3mysql;

use t3mysql;

-- Authentication Service

CREATE TABLE User (
    ID                   INT AUTO_INCREMENT PRIMARY KEY,
    Username             VARCHAR(100)  NOT NULL,
    Email                VARCHAR(255)  NOT NULL UNIQUE,
    Password             VARCHAR(255)  NOT NULL,
    CreateDate           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    LastModificationDate DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    ActiveFlag           BOOLEAN       NOT NULL DEFAULT TRUE
);

CREATE TABLE Role (
    ID                   INT AUTO_INCREMENT PRIMARY KEY,
    RoleName             VARCHAR(100)  NOT NULL UNIQUE,
    RoleDescription      TEXT,
    CreateDate           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    LastModificationDate DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE UserRole (
    ID                   INT AUTO_INCREMENT PRIMARY KEY,
    UserID               INT           NOT NULL,
    RoleID               INT           NOT NULL,
    ActiveFlag           BOOLEAN       NOT NULL DEFAULT TRUE,
    CreateDate           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    LastModificationDate DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_userrole_user FOREIGN KEY (UserID) REFERENCES User(ID),
    CONSTRAINT fk_userrole_role FOREIGN KEY (RoleID) REFERENCES Role(ID),
    UNIQUE KEY uq_user_role (UserID, RoleID)
);

CREATE TABLE RegistrationToken (
    ID             INT AUTO_INCREMENT PRIMARY KEY,
    Token          VARCHAR(512)  NOT NULL UNIQUE,
    Email          VARCHAR(255)  NOT NULL,
    ExpirationDate DATETIME      NOT NULL,
    CreateBy       INT           NOT NULL,
    CONSTRAINT fk_regtoken_user FOREIGN KEY (CreateBy) REFERENCES User(ID)
);


-- Application Service

CREATE TABLE ApplicationWorkFlow (
    ID                   INT AUTO_INCREMENT PRIMARY KEY,
    EmployeeID           CHAR(24)      NOT NULL,  -- FK to MongoDB Employee collection
    CreateDate           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    LastModificationDate DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    Status               VARCHAR(50)   NOT NULL,
    Comment              TEXT,
    ApplicationType      VARCHAR(100)  NOT NULL
);

CREATE TABLE DigitalDocument (
    ID          INT AUTO_INCREMENT PRIMARY KEY,
    Type        VARCHAR(100)  NOT NULL,
    isRequired  BOOLEAN       NOT NULL DEFAULT 0,
    Path        VARCHAR(500)  NOT NULL,
    Description TEXT,
    Title       VARCHAR(255)  NOT NULL
);


-- Housing Service

CREATE TABLE Landlord (
    ID        INT AUTO_INCREMENT PRIMARY KEY,
    FirstName VARCHAR(100) NOT NULL,
    LastName  VARCHAR(100) NOT NULL,
    Email     VARCHAR(255) NOT NULL UNIQUE,
    CellPhone VARCHAR(20)
);

CREATE TABLE House (
    ID          INT AUTO_INCREMENT PRIMARY KEY,
    LandlordID  INT          NOT NULL,
    Address     VARCHAR(500) NOT NULL,
    MaxOccupant INT          NOT NULL DEFAULT 1,
    CONSTRAINT fk_house_landlord FOREIGN KEY (LandlordID) REFERENCES Landlord(ID)
);

CREATE TABLE Facility (
    ID          INT AUTO_INCREMENT PRIMARY KEY,
    HouseID     INT          NOT NULL,
    Type        VARCHAR(100) NOT NULL,
    Description TEXT,
    Quantity    INT          NOT NULL DEFAULT 1,
    CONSTRAINT fk_facility_house FOREIGN KEY (HouseID) REFERENCES House(ID)
);

CREATE TABLE FacilityReport (
    ID           INT AUTO_INCREMENT PRIMARY KEY,
    FacilityID   INT          NOT NULL,
    EmployeeID   CHAR(24)     NOT NULL, -- FK to MongoDB Employee collection
    Title        VARCHAR(255) NOT NULL,
    Description  TEXT,
    CreateDate   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    Status       VARCHAR(50)  NOT NULL,
    CONSTRAINT fk_facilityreport_facility FOREIGN KEY (FacilityID) REFERENCES Facility(ID)
);

CREATE TABLE FacilityReportDetail (
    ID                   INT AUTO_INCREMENT PRIMARY KEY,
    FacilityReportID     INT      NOT NULL,
    EmployeeID           CHAR(24) NOT NULL,  -- FK to MongoDB Employee collection
    Comment              TEXT,
    CreateDate           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    LastModificationDate DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_facilityreportdetail_report FOREIGN KEY (FacilityReportID) REFERENCES FacilityReport(ID)
);


-- Insert Roles
INSERT INTO Role (
    ID,
    RoleName,
    RoleDescription,
    CreateDate,
    LastModificationDate
)
VALUES
(
    1,
    'HR',
    'Human Resources role',
    NOW(),
    NOW()
),
(
    2,
    'EMPLOYEE',
    'Regular employee role',
    NOW(),
    NOW()
);


-- Insert Default HR
-- INSERT INTO User (
--     Username,
--     Email,
--     Password,
--     CreateDate,
--     LastModificationDate,
--     ActiveFlag
-- )
-- VALUES (
--     'hr',
--     'hr@beaconfire.com',
--     'password',
--     NOW(),
--     NOW(),
--     1
-- );

-- INSERT INTO UserRole (
--     UserID,
--     RoleID,
--     ActiveFlag,
--     CreateDate,
--     LastModificationDate
-- )
-- VALUES (
--     (SELECT ID FROM User WHERE Email = 'hr@beaconfire.com'),
--     1,
--     1,
--     NOW(),
--     NOW()
-- );


