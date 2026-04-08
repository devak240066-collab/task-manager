package com.realtime.taskmanager.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

@Component
public class FirebaseConfig {

    @Value("${firebase.database.url:}")
    private String firebaseDatabaseUrl;

    @Value("${firebase.credentials.path:}")
    private String credentialsPath;

    @PostConstruct
    public void initialize() {
        try {
            if (FirebaseApp.getApps().isEmpty()) {
                InputStream serviceAccount = null;
                
                String envPath = System.getenv("GOOGLE_APPLICATION_CREDENTIALS");
                if (envPath != null && !envPath.isEmpty()) {
                    try {
                        serviceAccount = new FileInputStream(envPath);
                    } catch (IOException e) {
                        System.out.println("Could not read credentials from env path: " + envPath);
                    }
                }
                
                if (serviceAccount == null) {
                    serviceAccount = getClass().getClassLoader().getResourceAsStream("serviceAccountKey.json");
                }
                
                if (serviceAccount == null) {
                    System.out.println("WARNING: No Firebase credentials found. Using in-memory store.");
                    return;
                }

                FirebaseOptions.Builder builder = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount));
                
                if (firebaseDatabaseUrl != null && !firebaseDatabaseUrl.isEmpty()) {
                    builder.setDatabaseUrl(firebaseDatabaseUrl);
                }
                
                FirebaseApp.initializeApp(builder.build());
                System.out.println("Firebase initialized successfully!");
            }
        } catch (Exception e) {
            System.out.println("Firebase initialization failed: " + e.getMessage());
            System.out.println("Running with in-memory data store.");
        }
    }
}
