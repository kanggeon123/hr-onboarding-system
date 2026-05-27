package org.beaconfire.employee;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@Disabled("Full context requires cloud credentials (MONGODB_DATABASE, S3_ACCESS, etc.), skip in local env")
@SpringBootTest
class EmployeeApplicationTests {

    @Test
    void contextLoads() {
    }

}
