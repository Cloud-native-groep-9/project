package be.ucll.cloudnative.groep9.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import be.ucll.cloudnative.groep9.transactions.model.Category;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.repository.TransactionRepository;

@Configuration
public class MongoTestConfig {

    @Bean
    CommandLineRunner testDatabaseConnection(TransactionRepository repo) {
        return args -> {
            try {
                System.out.println("🚀 Testen van MongoDB verbinding...");

                Transaction test = new Transaction(50.0f, "Test Transactie", Category.OTHER, List.of());

                repo.save(test);

                System.out.println("✅ Succes! Transactie opgeslagen in MongoDB.");
                System.out.println("Gegenereerde ID: " + test.getId().id());

            } catch (Exception e) {
                System.err.println("❌ Fout bij verbinden met MongoDB: " + e.getMessage());
            }
        };
    }
}
