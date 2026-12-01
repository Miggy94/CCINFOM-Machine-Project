CREATE DATABASE IF NOT EXISTS `vehicleblocktracker`;
USE `vehicleblocktracker`;

DROP TABLE IF EXISTS `admin`;
DROP TABLE IF EXISTS `eventmedia_records`;
DROP TABLE IF EXISTS `blockingevent_records`;
DROP TABLE IF EXISTS `vehicle_records`;

-- ADMIN LOGIN (used by LoginController)
CREATE TABLE admin (
    username VARCHAR(50) PRIMARY KEY,
    password VARCHAR(255) NOT NULL -- Increased to 255 to support hashed passwords
);

INSERT INTO admin VALUES ('admin', 'admin123');

-- VEHICLE RECORDS
CREATE TABLE vehicle_records (
    plateNum VARCHAR(10) PRIMARY KEY, -- Expanded to 10 for 7-character plates + optional spaces
    manufacturer VARCHAR(50),
    color VARCHAR(50),
    type VARCHAR(50),
    blocking_counter INT DEFAULT 0 -- Managed entirely by triggers
);

-- BLOCKING EVENT RECORD MANAGEMENT
CREATE TABLE blockingevent_records (
    eventID INT AUTO_INCREMENT PRIMARY KEY,
    plateNum VARCHAR(10),
    incidentDate DATE DEFAULT (CURRENT_DATE),
    incidentTime TIME DEFAULT (CURRENT_TIME),
    incidentDesc VARCHAR(255),
    FOREIGN KEY (plateNum) REFERENCES vehicle_records(plateNum) ON DELETE CASCADE
);

-- EVENT MEDIA RECORD MANAGEMENT
CREATE TABLE eventmedia_records (
    mediaID INT AUTO_INCREMENT PRIMARY KEY,
    eventID INT,
    mediaType VARCHAR(255),
    dateUploaded DATE DEFAULT (CURRENT_DATE),
    timeUploaded TIME DEFAULT (CURRENT_TIME),
    mediaDesc VARCHAR(255),
    FOREIGN KEY (eventID) REFERENCES blockingevent_records(eventID) ON DELETE CASCADE
);

DELIMITER $$

-- Adding an incident raises the vehicle's blocking counter by 1
CREATE TRIGGER after_incident_insert
AFTER INSERT ON blockingevent_records
FOR EACH ROW
BEGIN
    IF NEW.plateNum IS NOT NULL THEN
        UPDATE vehicle_records
        SET blocking_counter = blocking_counter + 1
        WHERE plateNum = NEW.plateNum;
    END IF;
END$$

-- Changing the vehicle shifts counters (-1 from old vehicle, +1 to new vehicle)
CREATE TRIGGER after_incident_update
AFTER UPDATE ON blockingevent_records
FOR EACH ROW
BEGIN
    IF NOT (OLD.plateNum <=> NEW.plateNum) THEN
        IF OLD.plateNum IS NOT NULL THEN
            UPDATE vehicle_records
            SET blocking_counter = blocking_counter - 1
            WHERE plateNum = OLD.plateNum;
        END IF;
        IF NEW.plateNum IS NOT NULL THEN
            UPDATE vehicle_records
            SET blocking_counter = blocking_counter + 1
            WHERE plateNum = NEW.plateNum;
        END IF;
    END IF;
END$$

-- Deleting an incident lowers the vehicle's blocking counter by 1
CREATE TRIGGER after_incident_delete
AFTER DELETE ON blockingevent_records
FOR EACH ROW
BEGIN
    IF OLD.plateNum IS NOT NULL THEN
        UPDATE vehicle_records
        SET blocking_counter = blocking_counter - 1
        WHERE plateNum = OLD.plateNum;
    END IF;
END$$

DELIMITER ;