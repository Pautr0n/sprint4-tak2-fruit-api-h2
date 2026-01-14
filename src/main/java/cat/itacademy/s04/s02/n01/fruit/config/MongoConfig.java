package cat.itacademy.s04.s02.n01.fruit.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EnableMongoRepositories(basePackages = "cat.itacademy.s04.s02.n01.fruit.repository")
public class MongoConfig {
}
