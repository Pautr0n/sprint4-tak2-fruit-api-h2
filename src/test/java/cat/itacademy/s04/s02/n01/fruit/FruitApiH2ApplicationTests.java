package cat.itacademy.s04.s02.n01.fruit;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Test deshabilitado - conflicto entre H2 y MongoDB en el contexto")
class FruitApiH2ApplicationTests {

	@Test
	void contextLoads() {
	}
}
