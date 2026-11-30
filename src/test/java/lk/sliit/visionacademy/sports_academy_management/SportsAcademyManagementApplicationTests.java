package lk.sliit.visionacademy.sports_academy_management;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:visionacademytest;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "academy.bootstrap.admin.username=",
        "academy.bootstrap.admin.password="
})
class SportsAcademyManagementApplicationTests {

	@Test
	void contextLoads() {
	}

}
