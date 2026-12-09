package com.acel.webdev2.service.toolshare;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

@Service
public class MemberCertificationService {

    private final JdbcTemplate jdbcTemplate;

    public MemberCertificationService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void registerMemberWithCertification(
            Integer memberId, String name, String phone,
            LocalDate membershipStartDate, Integer certificationId,
            LocalDate completionDate) {

        jdbcTemplate.update(
            "INSERT INTO member (member_id, name, phone, membership_start_date) VALUES (?, ?, ?, ?)",
            memberId, name, phone, membershipStartDate
        );

        jdbcTemplate.update(
            "INSERT INTO membercertification (member_id, certification_id, completion_date) VALUES (?, ?, ?)",
            memberId, certificationId, completionDate
        );
    }
}
