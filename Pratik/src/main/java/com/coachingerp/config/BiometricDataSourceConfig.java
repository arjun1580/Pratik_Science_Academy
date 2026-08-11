package com.coachingerp.config;

import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
@EnableConfigurationProperties(BiometricAttendanceProperties.class)
@ConditionalOnProperty(prefix = "app.biometric", name = "enabled", havingValue = "true")
public class BiometricDataSourceConfig {

    @Bean(name = "biometricDataSource")
    public DataSource biometricDataSource(BiometricAttendanceProperties properties) {
        BiometricAttendanceProperties.DataSource source = properties.getDatasource();
        return DataSourceBuilder.create()
                .driverClassName(source.getDriverClassName())
                .url(source.getUrl())
                .username(source.getUsername())
                .password(source.getPassword())
                .build();
    }

    @Bean(name = "biometricJdbcTemplate")
    public JdbcTemplate biometricJdbcTemplate(@Qualifier("biometricDataSource") DataSource biometricDataSource) {
        return new JdbcTemplate(biometricDataSource);
    }
}
