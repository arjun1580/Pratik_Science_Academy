package com.coachingerp.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Slf4j
@Configuration
public class FirebaseConfig {

    public FirebaseConfig(@Value("${app.firebase.credentials-path:}") String credentialsPath) {
        if (!StringUtils.hasText(credentialsPath) || !FirebaseApp.getApps().isEmpty()) {
            return;
        }
        File credentialsFile = new File(credentialsPath);
        if (!credentialsFile.exists()) {
            log.warn("Firebase initialization skipped: credentials file does not exist at {}", credentialsFile.getAbsolutePath());
            return;
        }
        try (FileInputStream serviceAccount = new FileInputStream(credentialsPath)) {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();
            FirebaseApp.initializeApp(options);
            log.info("Firebase initialized from {}", credentialsFile.getAbsolutePath());
        } catch (IOException exception) {
            log.warn("Firebase initialization skipped for {}: {}", credentialsFile.getAbsolutePath(), exception.getMessage());
        }
    }
}
