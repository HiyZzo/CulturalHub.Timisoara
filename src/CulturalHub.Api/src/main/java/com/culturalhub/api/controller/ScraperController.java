package com.culturalhub.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/admin/scraper")
public class ScraperController {

    private static final int TIMEOUT_SECONDS = 90;
    private static final int MAX_OUTPUT_LENGTH = 4000;
    private final AtomicBoolean isRunning = new AtomicBoolean(false);

    @PostMapping("/run")
    public ResponseEntity<Map<String, Object>> runScraper() {
        if (!isRunning.compareAndSet(false, true)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "success", false,
                    "exitCode", -1,
                    "summary", "Sincronizarea este deja în desfășurare."
            ));
        }

        try {
            File workingDir = new File(System.getProperty("user.dir"));
            File scriptFile = new File(workingDir, "python-scraper/visit_timisoara.py");
            if (!scriptFile.exists()) {
                File fallbackDir = new File(workingDir, "src/CulturalHub.Api");
                if (new File(fallbackDir, "python-scraper/visit_timisoara.py").exists()) {
                    workingDir = fallbackDir;
                }
            }

            ProcessBuilder pb = new ProcessBuilder("py", "python-scraper/visit_timisoara.py");
            pb.directory(workingDir);
            pb.environment().put("PYTHONIOENCODING", "utf-8");
            pb.redirectErrorStream(true);

            Process process = pb.start();

            StringBuilder outputBuilder = new StringBuilder();
            String summaryLine = null;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    outputBuilder.append(line).append("\n");
                    if (line.contains("Rezumat API:")) {
                        summaryLine = line.trim();
                    }
                }
            }

            boolean finished = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                Map<String, Object> timeoutBody = new HashMap<>();
                timeoutBody.put("success", false);
                timeoutBody.put("exitCode", -1);
                timeoutBody.put("summary", "Sincronizarea a depășit timpul limită (" + TIMEOUT_SECONDS + "s).");
                timeoutBody.put("output", truncateOutput(outputBuilder.toString()));
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(timeoutBody);
            }

            int exitCode = process.exitValue();
            boolean success = exitCode == 0;
            String summary = summaryLine != null
                    ? summaryLine
                    : (success ? "Sincronizare finalizată cu succes." : "Sincronizarea a eșuat (cod " + exitCode + ").");

            Map<String, Object> body = new HashMap<>();
            body.put("success", success);
            body.put("exitCode", exitCode);
            body.put("summary", summary);
            body.put("output", truncateOutput(outputBuilder.toString()));

            return success
                    ? ResponseEntity.ok(body)
                    : ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "exitCode", -1,
                    "summary", "Eroare la pornirea scriptului de sincronizare: " + e.getMessage()
            ));
        } finally {
            isRunning.set(false);
        }
    }

    private String truncateOutput(String output) {
        if (output == null) return "";
        if (output.length() <= MAX_OUTPUT_LENGTH) return output;
        return output.substring(0, MAX_OUTPUT_LENGTH) + "\n... [trunchiat]";
    }
}
