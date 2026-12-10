package com.acel.webdev2;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "WEEK16_MYSQL_IT", matches = "true")
class Webdev2ApplicationTests {

	@DynamicPropertySource
	static void dedicatedMySqlDatabase(DynamicPropertyRegistry registry) {
		Week16MySqlTestSupport.registerProperties(registry);
	}

	@Test
	void contextLoads() {
	}

}
