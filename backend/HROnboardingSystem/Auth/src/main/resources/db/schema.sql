-- Auth service local MySQL schema
-- Usage:
--   mysql -u root -p < src/main/resources/db/schema.sql
-- Or in MySQL client:
--   source /path/to/schema.sql;

CREATE DATABASE IF NOT EXISTS hr_auth
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE hr_auth;

SET FOREIGN_KEY_CHECKS = 0;

-- Drop Hibernate auto-created lowercase tables (if any)
DROP TABLE IF EXISTS registration_token;
DROP TABLE IF EXISTS user_role;
DROP TABLE IF EXISTS `user`;
DROP TABLE IF EXISTS role;

-- Drop schema.sql PascalCase tables
DROP TABLE IF EXISTS RegistrationToken;
DROP TABLE IF EXISTS UserRole;
DROP TABLE IF EXISTS `User`;
DROP TABLE IF EXISTS Role;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE Role (
    ID BIGINT NOT NULL AUTO_INCREMENT,
    RoleName VARCHAR(50) NOT NULL,
    RoleDescription VARCHAR(255) NULL,
    CreateDate DATETIME(6) NOT NULL,
    LastModificationDate DATETIME(6) NOT NULL,
    PRIMARY KEY (ID),
    UNIQUE KEY uk_role_name (RoleName)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `User` (
    ID BIGINT NOT NULL AUTO_INCREMENT,
    Username VARCHAR(100) NOT NULL,
    Email VARCHAR(255) NOT NULL,
    Password VARCHAR(255) NOT NULL,
    CreateDate DATETIME(6) NOT NULL,
    LastModificationDate DATETIME(6) NOT NULL,
    ActiveFlag TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (ID),
    UNIQUE KEY uk_user_username (Username),
    UNIQUE KEY uk_user_email (Email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE UserRole (
    ID BIGINT NOT NULL AUTO_INCREMENT,
    UserID BIGINT NOT NULL,
    RoleID BIGINT NOT NULL,
    ActiveFlag TINYINT(1) NOT NULL DEFAULT 1,
    CreateDate DATETIME(6) NOT NULL,
    LastModificationDate DATETIME(6) NOT NULL,
    PRIMARY KEY (ID),
    CONSTRAINT fk_userrole_user FOREIGN KEY (UserID) REFERENCES `User` (ID),
    CONSTRAINT fk_userrole_role FOREIGN KEY (RoleID) REFERENCES Role (ID),
    UNIQUE KEY uk_user_role (UserID, RoleID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE RegistrationToken (
    ID BIGINT NOT NULL AUTO_INCREMENT,
    Token VARCHAR(64) NOT NULL,
    Email VARCHAR(255) NOT NULL,
    ExpirationDate DATETIME(6) NOT NULL,
    CreateBy BIGINT NOT NULL,
    CreateDate DATETIME(6) NOT NULL,
    PRIMARY KEY (ID),
    UNIQUE KEY uk_registration_token (Token),
    KEY idx_registration_token_email (Email),
    CONSTRAINT fk_registration_token_createby FOREIGN KEY (CreateBy) REFERENCES `User` (ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Optional seed roles (HR user is created automatically by DataInitializer on app startup)
INSERT INTO Role (RoleName, RoleDescription, CreateDate, LastModificationDate)
VALUES
    ('HR', 'Human Resources role', NOW(6), NOW(6)),
    ('EMPLOYEE', 'Employee role', NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE LastModificationDate = VALUES(LastModificationDate);
