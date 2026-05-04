-- Initial Admin User
INSERT INTO hospital_users (username, password_hash, full_name, role, email, phone, is_active) 
VALUES ('admin', 'admin123', 'System Administrator', 'ADMIN', 'admin@medilink.com', '9998887776', true);

-- Sample Patients
INSERT INTO patients (patient_name, age, gender, current_ailment, status, bill_amount, days_stayed) 
VALUES ('John Doe', 45, 'Male', 'Fever', 'ADMITTED', 0.0, 0);

INSERT INTO patients (patient_name, age, gender, current_ailment, status, bill_amount, days_stayed) 
VALUES ('Jane Smith', 30, 'Female', 'Headache', 'TREATED', 1250.0, 2);

-- Infrastructure
INSERT INTO wards (ward_no, ward_type, total_beds, available_beds, floor_no) VALUES ('W-101', 'ICU', 10, 8, 1);

INSERT INTO lab_facilities (test_name, test_code, test_description, cost, is_available)
VALUES ('Blood Test', 'BT-01', 'General blood count', 500.0, true);

INSERT INTO equipment (equipment_name, equipment_type, total_count, available_count, ward_no)
VALUES ('Ventilator V1', 'VENTILATOR', 5, 2, 'W-101');