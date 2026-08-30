package be.ucll.cloudnative.groep9.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.azure.cosmos.CosmosClientBuilder;
import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.spring.data.cosmos.config.AbstractCosmosConfiguration;
import com.azure.spring.data.cosmos.repository.config.EnableCosmosRepositories;

@Configuration
@EnableCosmosRepositories(basePackages = "be.ucll.cloudnative.groep9")
public class CosmosConfiguration extends AbstractCosmosConfiguration {

    private final CosmosConfig cosmosConfig;

    public CosmosConfiguration(CosmosConfig cosmosConfig) {
        this.cosmosConfig = cosmosConfig;
    }

    @Bean
    public CosmosClientBuilder getCosmosClientBuilder() {
        final var credential = new DefaultAzureCredentialBuilder()
                .build();

        final var builder = new CosmosClientBuilder()
                .endpoint(cosmosConfig.uri())
                .gatewayMode()
                .endpointDiscoveryEnabled(false);

        return cosmosConfig.key().isBlank()
                ? builder.credential(credential)
                : builder.key(cosmosConfig.key());
    }

    @Override
    protected String getDatabaseName() {
        return cosmosConfig.database();
    }
}