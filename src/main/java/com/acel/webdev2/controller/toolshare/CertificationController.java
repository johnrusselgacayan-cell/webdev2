package com.acel.webdev2.controller.toolshare;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/toolshare/certifications")
public class CertificationController {

    private final JdbcTemplate jdbcTemplate;

    public CertificationController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<CertificationOption> getCertifications() {
        return jdbcTemplate.query(
                "SELECT certification_id, name FROM certification ORDER BY certification_id",
                (resultSet, rowNumber) -> new CertificationOption(
                        resultSet.getInt("certification_id"),
                        resultSet.getString("name")
                )
        );
    }

    public record CertificationOption(Integer certificationId, String name) {
    }
}
