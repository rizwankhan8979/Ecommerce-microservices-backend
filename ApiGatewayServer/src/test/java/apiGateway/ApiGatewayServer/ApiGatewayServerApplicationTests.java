package apiGateway.ApiGatewayServer;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@org.springframework.test.context.TestPropertySource(properties = "jwt.secret=unit-test-only-not-a-production-signing-key")
class ApiGatewayServerApplicationTests {

	@Test
	void contextLoads() {
	}

}
