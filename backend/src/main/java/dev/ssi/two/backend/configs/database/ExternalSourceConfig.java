package dev.ssi.two.backend.configs.database;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class ExternalSourceConfig {
    @Bean
    @ConfigurationProperties("spring.datasource.external")
    public DataSourceProperties externalDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Qualifier("externalDataSource")
    public DataSource externalDataSource() {
        return externalDataSourceProperties().initializeDataSourceBuilder().build();
    }
}