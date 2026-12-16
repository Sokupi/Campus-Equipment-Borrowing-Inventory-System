CREATE DATABASE IF NOT EXISTS equiptrack_db;
USE equiptrack_db;

CREATE TABLE IF NOT EXISTS users (
 user_id INT AUTO_INCREMENT PRIMARY KEY,
 username VARCHAR(50) NOT NULL UNIQUE,
 full_name VARCHAR(100) NOT NULL,
 student_no VARCHAR(30) UNIQUE,
 role ENUM('Student/Borrower','Custodian/Admin') NOT NULL,
 password_hash CHAR(64) NOT NULL,
 is_active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS equipment (
 equipment_id INT AUTO_INCREMENT PRIMARY KEY,
 item_code VARCHAR(30) NOT NULL UNIQUE,
 item_name VARCHAR(120) NOT NULL,
 category VARCHAR(80) NOT NULL,
 total_qty INT NOT NULL,
 available_qty INT NOT NULL,
 maintenance_qty INT NOT NULL DEFAULT 0,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT chk_equipment_qty CHECK (total_qty >= 0 AND available_qty >= 0
 AND maintenance_qty >= 0 AND available_qty + maintenance_qty <= total_qty)
);

CREATE TABLE IF NOT EXISTS reservations (
 reservation_id INT AUTO_INCREMENT PRIMARY KEY,
 user_id INT NOT NULL,
 equipment_id INT NOT NULL,
 quantity INT NOT NULL DEFAULT 1,
 start_datetime DATETIME NOT NULL,
 end_datetime DATETIME NOT NULL,
 status ENUM('Pending','Approved','Rejected','Cancelled','Completed') NOT NULL DEFAULT 'Pending',
 approved_by INT NULL,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY (user_id) REFERENCES users(user_id),
 FOREIGN KEY (equipment_id) REFERENCES equipment(equipment_id),
 FOREIGN KEY (approved_by) REFERENCES users(user_id),
 CONSTRAINT chk_res_quantity CHECK (quantity > 0),
 CONSTRAINT chk_res_dates CHECK (end_datetime > start_datetime)
);

CREATE TABLE IF NOT EXISTS borrow_transactions (
 tx_id VARCHAR(30) PRIMARY KEY,
 user_id INT NOT NULL,
 equipment_id INT NOT NULL,
 reservation_id INT NULL UNIQUE,
 borrow_date DATE NOT NULL,
 due_date DATE NOT NULL,
 status ENUM('Pending','Active','Returned','Overdue','Rejected') NOT NULL DEFAULT 'Pending',
 approved_by INT NULL,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY (user_id) REFERENCES users(user_id),
 FOREIGN KEY (equipment_id) REFERENCES equipment(equipment_id),
 FOREIGN KEY (reservation_id) REFERENCES reservations(reservation_id),
 FOREIGN KEY (approved_by) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS return_logs (
 return_id INT AUTO_INCREMENT PRIMARY KEY,
 tx_id VARCHAR(30) NOT NULL UNIQUE,
 return_date DATE NOT NULL,
 item_condition ENUM('Good','Damaged') NOT NULL,
 remarks VARCHAR(500),
 FOREIGN KEY (tx_id) REFERENCES borrow_transactions(tx_id)
);

CREATE TABLE IF NOT EXISTS maintenance_logs (
 maintenance_id INT AUTO_INCREMENT PRIMARY KEY,
 equipment_id INT NOT NULL,
 reported_by INT NOT NULL,
 issue_description VARCHAR(500) NOT NULL,
 quantity_affected INT NOT NULL DEFAULT 1,
 reported_date DATE NOT NULL DEFAULT (CURRENT_DATE),
 maintenance_status ENUM('Pending','In Progress','Completed') NOT NULL DEFAULT 'Pending',
 resolved_date DATE NULL,
 FOREIGN KEY (equipment_id) REFERENCES equipment(equipment_id),
 FOREIGN KEY (reported_by) REFERENCES users(user_id),
 CONSTRAINT chk_maint_qty CHECK (quantity_affected > 0)
);

INSERT INTO users(username,full_name,student_no,role,password_hash)
VALUES
('custodian','EquipTrack Custodian',NULL,'Custodian/Admin','3eb3fe66b31e3b4d10fa70b5cad49c7112294af6ae4e476a1c405155d45aa121'),
('student01','Demo Student','202600001','Student/Borrower','cb2433073edb25ca77f0445dcdbd7e7c568196eef1cd54da7228ddd227240e2e')
ON DUPLICATE KEY UPDATE username=VALUES(username);

INSERT INTO equipment(item_code,item_name,category,total_qty,available_qty,maintenance_qty)
VALUES
('AV-101','Epson HDMI Projector','Audio-Visual',4,4,0),
('AV-102','Canon EOS DSLR Camera','Photography',2,2,0),
('LAB-201','Arduino Uno Starter Kit','Electronics',6,6,0),
('NET-301','USB-C to HDMI Adapter','Accessories',10,10,0)
ON DUPLICATE KEY UPDATE item_code=VALUES(item_code);
