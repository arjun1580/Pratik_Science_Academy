package com.coachingerp.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.biometric")
public class BiometricAttendanceProperties {

    private boolean enabled = false;
    private String tableName = "dbo.AttLog";
    private String pollInterval = "5";
    private int batchSize = 15;
    private final DataSource datasource = new DataSource();



    @Getter
    @Setter
    public static class DataSource {
        private String url;
        private String username;
        private String password;
        private String driverClassName = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
    }
}
