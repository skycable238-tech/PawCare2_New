package com.pawcare;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import com.pawcare.core.*;
import com.pawcare.service.*;
import com.pawcare.store.FirestoreStore;
import com.pawcare.store.MemoryStore;
import com.pawcare.web.Router;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.ZoneId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class PawCareApplication {
    private static final Logger log = LoggerFactory.getLogger(PawCareApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(PawCareApplication.class, args);
    }

    @Bean
    Clock clock() { return Clock.system(ZoneId.of("Asia/Manila")); }

    @Bean
    Store store(@Value("${pawcare.firebase-key}") String keyPath) throws IOException {
        Path keyFile = Path.of(keyPath);
        if (!Files.isRegularFile(keyFile) || Files.size(keyFile) == 0) {
            log.warn("Firebase key '{}' is missing or empty; starting PawCare with in-memory storage.", keyPath);
            return new MemoryStore();
        }

        try (InputStream key = new FileInputStream(keyFile.toFile())) {
            FirebaseApp.initializeApp(FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(key)).build());
            return new FirestoreStore(FirestoreClient.getFirestore());
        } catch (RuntimeException | IOException error) {
            log.warn("Firebase could not be initialized; starting PawCare with in-memory storage.", error);
            return new MemoryStore();
        }
    }

    @Bean
    Passwords passwords() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return new Passwords() {
            public String hash(String raw) { return encoder.encode(raw); }
            public boolean matches(String raw, String hash) { return encoder.matches(raw, hash); }
        };
    }

    @Bean
    Tokens tokens(@Value("${pawcare.token-secret}") String secret, Clock clock) { return new Tokens(secret, clock); }

    @Bean
    AccountService accountService(Store s, Passwords p, Tokens t, Clock c) { return new AccountService(s, p, t, c); }

    @Bean
    ClinicService clinicService(Store s, Clock c) { return new ClinicService(s, c); }

    @Bean
    AppointmentService appointmentService(Store s, ClinicService cs, Clock c) { return new AppointmentService(s, cs, c); }

    @Bean
    Router router(AccountService a, ClinicService c, AppointmentService p) { return new Router(a, c, p); }

    @Bean
    CommandLineRunner seed(AccountService accounts, ClinicService clinic,
                           @Value("${pawcare.admin-email}") String email,
                           @Value("${pawcare.admin-password}") String password) {
        return args -> {
            accounts.seedAdmin(email, password);
            clinic.seedServices();
        };
    }
}
