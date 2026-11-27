#Create Database: GP1_Employees
CREATE DATABASE GP1_Employees;

#Use GP1_Employees
USE GP1_Employees;

#Create Table: Admin
CREATE TABLE admin(
	employee_id INT,
    username VARCHAR(100),
    password VARCHAR(100)
);

#Insert Initial Values
INSERT INTO admin (username, password)
VALUES ("admin", "admin123");

CREATE TABLE employee(
	id INT,
    employee_id VARCHAR(100),
    firstName VARCHAR(100),
    lastName VARCHAR(100),
    gender VARCHAR(100),
    phoneNum VARCHAR(100),
    position VARCHAR(100),
    image VARCHAR(100),
    date DATE
);




