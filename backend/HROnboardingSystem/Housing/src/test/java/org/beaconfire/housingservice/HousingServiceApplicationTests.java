package org.beaconfire.housingservice;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@Disabled("Requires live DB connection via env vars — skipped in CI/local unit test runs")
@SpringBootTest
class HousingServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
