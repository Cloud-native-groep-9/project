package be.ucll.cloudnative.groep9.config;

import java.util.List;
import java.util.UUID;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.DefaultMongoTypeMapper;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

import be.ucll.cloudnative.groep9.transactions.model.TransactionId;
import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;

@Configuration
public class MongoConfig {

    @Bean
    public MongoCustomConversions customConversions() {
        return new MongoCustomConversions(List.of(
                new UserIdWritingConverter(),
                new UserIdReadingConverter(),
                new WalletIdWritingConverter(),
                new WalletIdReadingConverter(),
                new TransactionIdWritingConverter(),
                new TransactionIdReadingConverter()));
    }

    @Bean
    public MappingMongoConverter mappingMongoConverter(MongoDatabaseFactory factory,
            MongoMappingContext context,
            MongoCustomConversions conversions) {
        final var dbRefResolver = new DefaultDbRefResolver(factory);
        final var mappingConverter = new MappingMongoConverter(dbRefResolver, context);

        mappingConverter.setCustomConversions(conversions);
        // Verwijder _class veld
        mappingConverter.setTypeMapper(new DefaultMongoTypeMapper(null));

        return mappingConverter;
    }

    @WritingConverter
    private static class UserIdWritingConverter implements Converter<UserId, UUID> {
        @Override
        public UUID convert(UserId source) {
            return source.id();
        }
    }

    @ReadingConverter
    private static class UserIdReadingConverter implements Converter<UUID, UserId> {
        @Override
        public UserId convert(UUID source) {
            return new UserId(source);
        }
    }

    @WritingConverter
    private static class WalletIdWritingConverter implements Converter<WalletId, UUID> {
        @Override
        public UUID convert(WalletId source) {
            return source.id();
        }
    }

    @ReadingConverter
    private static class WalletIdReadingConverter implements Converter<UUID, WalletId> {
        @Override
        public WalletId convert(UUID source) {
            return new WalletId(source);
        }
    }

    @WritingConverter
    private static class TransactionIdWritingConverter implements Converter<TransactionId, UUID> {
        @Override
        public UUID convert(TransactionId source) {
            return source.id();
        }
    }

    @ReadingConverter
    private static class TransactionIdReadingConverter implements Converter<UUID, TransactionId> {
        @Override
        public TransactionId convert(UUID source) {
            return new TransactionId(source);
        }
    }
}