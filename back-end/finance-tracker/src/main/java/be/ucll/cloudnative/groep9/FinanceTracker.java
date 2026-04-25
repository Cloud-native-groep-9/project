package be.ucll.cloudnative.groep9;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FinanceTracker {

    public static void main(String[] args) {
        SpringApplication.run(FinanceTracker.class, args);
    }
}