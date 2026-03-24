package gr.aueb.gym.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Scanner;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;


public class IntegrationBase {

    @Inject
    EntityManager em;

    @Transactional
    @BeforeEach
    public void initDb() {
        InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream("import.sql");
        String sql = convertStreamToString(in);
        try {
            in.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // Split on semicolons and execute each statement individually.
        // Necessary because H2 does not reliably support multi-statement batches
        // with cross-statement FK dependencies via a single prepareStatement call.
        for (String raw : sql.split(";")) {
            // Strip comment lines (lines starting with --) and trim whitespace
            StringBuilder cleaned = new StringBuilder();
            for (String line : raw.split("\\R")) {
                String trimmedLine = line.trim();
                if (!trimmedLine.startsWith("--")) {
                    cleaned.append(line).append("\n");
                }
            }
            String statement = cleaned.toString().trim();
            if (statement.isEmpty()) {
                continue;
            }
            em.createNativeQuery(statement).executeUpdate();
            em.flush();
        }
    }

    private String convertStreamToString(InputStream in) {
        @SuppressWarnings("resource")
        Scanner s = new Scanner(in, "UTF-8").useDelimiter("\\A");
        return s.hasNext() ? s.next() : "";
    }
}
