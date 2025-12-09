package dev.ssi.two.backend.configs.database;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

@Configuration
public class InternalSourceConfig {
    @Bean
    @ConfigurationProperties("spring.datasource")
    public DataSourceProperties internalDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    @Qualifier("internalDataSource")
    public DataSource internalDataSource() {
        return internalDataSourceProperties().initializeDataSourceBuilder().build();
    }
}