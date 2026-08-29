package be.ucll.cloudnative.groep9.config;

import be.ucll.cloudnative.groep9.metrics.MetricResponseDiagnosticsProcessor;
import com.azure.spring.data.cosmos.config.CosmosConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.azure.cosmos.CosmosClientBuilder;
import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.spring.data.cosmos.config.AbstractCosmosConfiguration;
import com.azure.spring.data.cosmos.repository.config.EnableCosmosRepositories;

@Configuration
@EnableCosmosRepositories(basePackages = "be.ucll.cloudnative.groep9")
public class CosmosConfiguration extends AbstractCosmosConfiguration {

    private final CosmosProperties cosmosProperties;

    public CosmosConfiguration(CosmosProperties cosmosProperties) {
        this.cosmosProperties = cosmosProperties;
    }

    @Bean
    public CosmosClientBuilder getCosmosClientBuilder() {
        final var credential = new DefaultAzureCredentialBuilder()
                .build();

        final var builder = new CosmosClientBuilder()
                .endpoint(cosmosProperties.uri())
                .gatewayMode()
                .endpointDiscoveryEnabled(false);

        return cosmosProperties.key().isBlank()
                ? builder.credential(credential)
                : builder.key(cosmosProperties.key());
    }

    @Bean
    @Override
    public CosmosConfig cosmosConfig(){
        return CosmosConfig.builder()
                .responseDiagnosticsProcessor(new MetricResponseDiagnosticsProcessor())
                .enableQueryMetrics(true)
                .build();
    }

    @Override
    protected String getDatabaseName() {
        return cosmosProperties.database();
    }
}