-- Run once as the schema owner against a verified, empty release database.
-- This file intentionally contains no DROP, database creation, or user creation.

CREATE TABLE member (
    member_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    membership_start_date DATE NOT NULL,
    PRIMARY KEY (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE storagelocation (
    location_code VARCHAR(20) NOT NULL,
    description VARCHAR(150) NOT NULL,
    PRIMARY KEY (location_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE certification (
    certification_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    PRIMARY KEY (certification_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE tool (
    tool_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    purchase_date DATE NOT NULL,
    location_code VARCHAR(20) NOT NULL,
    PRIMARY KEY (tool_id),
    KEY fk_tool_location (location_code),
    CONSTRAINT fk_tool_location FOREIGN KEY (location_code)
        REFERENCES storagelocation (location_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE borrowing (
    member_id INT NOT NULL,
    tool_id INT NOT NULL,
    borrow_date DATE NOT NULL,
    return_date DATE DEFAULT NULL,
    PRIMARY KEY (member_id, tool_id, borrow_date),
    KEY fk_borrowing_tool (tool_id),
    CONSTRAINT fk_borrowing_member FOREIGN KEY (member_id)
        REFERENCES member (member_id),
    CONSTRAINT fk_borrowing_tool FOREIGN KEY (tool_id)
        REFERENCES tool (tool_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE membercertification (
    member_id INT NOT NULL,
    certification_id INT NOT NULL,
    completion_date DATE NOT NULL,
    PRIMARY KEY (member_id, certification_id),
    KEY fk_member_cert_certification (certification_id),
    CONSTRAINT fk_member_cert_certification FOREIGN KEY (certification_id)
        REFERENCES certification (certification_id),
    CONSTRAINT fk_member_cert_member FOREIGN KEY (member_id)
        REFERENCES member (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE toolcertification (
    tool_id INT NOT NULL,
    certification_id INT NOT NULL,
    PRIMARY KEY (tool_id, certification_id),
    KEY fk_tool_cert_certification (certification_id),
    CONSTRAINT fk_tool_cert_certification FOREIGN KEY (certification_id)
        REFERENCES certification (certification_id),
    CONSTRAINT fk_tool_cert_tool FOREIGN KEY (tool_id)
        REFERENCES tool (tool_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE webdev2_task (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(500) DEFAULT NULL,
    completed BIT(1) NOT NULL DEFAULT b'0',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE SQL SECURITY INVOKER VIEW v_borrowing_report AS
SELECT
    b.member_id AS member_id,
    m.name AS member_name,
    b.tool_id AS tool_id,
    t.name AS tool_name,
    b.borrow_date AS borrow_date,
    b.return_date AS return_date,
    CASE WHEN b.return_date IS NULL THEN 'Borrowed' ELSE 'Returned' END AS borrowing_status
FROM borrowing b
JOIN member m ON m.member_id = b.member_id
JOIN tool t ON t.tool_id = b.tool_id;
