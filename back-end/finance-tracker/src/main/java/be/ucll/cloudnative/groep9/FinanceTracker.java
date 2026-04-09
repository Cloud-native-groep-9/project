package be.ucll.cloudnative.groep9;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class FinanceTracker {
    public static void main(String[] args) {
        SpringApplication.run(FinanceTracker.class, args);
        System.out.println("Work backend only");
    }
}