package org.beaconfire.gateway;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Context-loading integration test.
 * <p>
 * Disabled because it requires live infrastructure:
 * Spring Cloud Config Server (port 8888) + Netflix Eureka.
 * Run it manually in a properly configured environment.
 */
@SpringBootTest
@Disabled("Requires live Config Server and Eureka – run manually in integration environment")
class GatewayApplicationTests {

    @Test
    void contextLoads() {
    }
}
