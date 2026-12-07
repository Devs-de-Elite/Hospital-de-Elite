package com.elite.hospital;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.mongodb.uri=mongodb://127.0.0.1:1/hospital_elite_teste?serverSelectionTimeoutMS=500")
class HospitalApplicationTests {

	@Test
	void contextLoads() {
	}

}
