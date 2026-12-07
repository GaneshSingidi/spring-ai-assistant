package com.example.springaihello;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Requires live PostgreSQL and Ollama instances")
class SpringAiHelloApplicationTests {

    @Test
    void contextLoads() {
    }
}
