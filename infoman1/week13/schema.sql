CREATE DATABASE IF NOT EXISTS toolshare_week13_test;
USE toolshare_week13_test;

CREATE TABLE IF NOT EXISTS storagelocation (
    location_code VARCHAR(20) NOT NULL,
    description VARCHAR(150) NOT NULL,
    PRIMARY KEY (location_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS member (
    member_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    membership_start_date DATE NOT NULL,
    PRIMARY KEY (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS certification (
    certification_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    PRIMARY KEY (certification_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tool (
    tool_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    purchase_date DATE NOT NULL,
    location_code VARCHAR(20) NOT NULL,
    PRIMARY KEY (tool_id),
    KEY fk_tool_location (location_code),
    CONSTRAINT fk_tool_location
        FOREIGN KEY (location_code)
        REFERENCES storagelocation (location_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS borrowing (
    member_id INT NOT NULL,
    tool_id INT NOT NULL,
    borrow_date DATE NOT NULL,
    return_date DATE DEFAULT NULL,
    PRIMARY KEY (member_id, tool_id, borrow_date),
    KEY fk_borrowing_tool (tool_id),
    CONSTRAINT fk_borrowing_member
        FOREIGN KEY (member_id) REFERENCES member (member_id),
    CONSTRAINT fk_borrowing_tool
        FOREIGN KEY (tool_id) REFERENCES tool (tool_id),
    CONSTRAINT chk_borrowing_return_date
        CHECK (return_date IS NULL OR return_date >= borrow_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS membercertification (
    member_id INT NOT NULL,
    certification_id INT NOT NULL,
    completion_date DATE NOT NULL,
    PRIMARY KEY (member_id, certification_id),
    KEY fk_member_cert_certification (certification_id),
    CONSTRAINT fk_member_cert_member
        FOREIGN KEY (member_id) REFERENCES member (member_id),
    CONSTRAINT fk_member_cert_certification
        FOREIGN KEY (certification_id) REFERENCES certification (certification_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS toolcertification (
    tool_id INT NOT NULL,
    certification_id INT NOT NULL,
    PRIMARY KEY (tool_id, certification_id),
    KEY fk_tool_cert_certification (certification_id),
    CONSTRAINT fk_tool_cert_tool
        FOREIGN KEY (tool_id) REFERENCES tool (tool_id),
    CONSTRAINT fk_tool_cert_certification
        FOREIGN KEY (certification_id) REFERENCES certification (certification_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
