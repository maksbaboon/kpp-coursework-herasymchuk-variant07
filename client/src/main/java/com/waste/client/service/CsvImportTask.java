package com.waste.client.service;

import com.waste.client.model.ContainerSite;
import com.waste.client.net.ApiClient;
import javafx.concurrent.Task;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

public class CsvImportTask extends Task<String> {
    private final File csvFile;
    private final ApiClient api;

    public CsvImportTask(File csvFile, ApiClient api) {
        this.csvFile = csvFile;
        this.api = api;
    }

    @Override
    protected String call() throws Exception {
        List<String> lines = Files.readAllLines(csvFile.toPath(), StandardCharsets.UTF_8);
        int total = lines.size();
        int imported = 0;
        int failed = 0;
        StringBuilder report = new StringBuilder();

        for (int i = 0; i < total; i++) {
            if (isCancelled()) {
                break;
            }
            String raw = lines.get(i).trim();
            updateProgress(i + 1, total);

            if (raw.isEmpty() || raw.startsWith("#")) {
                continue;
            }
            // Пропускаємо заголовок CSV, якщо він є
            if (i == 0 && raw.toLowerCase().startsWith("code")) {
                continue;
            }

            try {
                String[] parts = raw.split(";");
                if (parts.length < 4) {
                    parts = raw.split(",");
                }
                if (parts.length < 4) {
                    throw new IllegalArgumentException("Очікується 4 стовпці (code;address;district;containersCount)");
                }
                String code = parts[0].trim();
                String address = parts[1].trim();
                String district = parts[2].trim();
                int containers = Integer.parseInt(parts[3].trim());

                api.addSite(new ContainerSite(null, code, address, district, containers));
                imported++;
            } catch (Exception ex) {
                failed++;
                report.append("Рядок ").append(i + 1).append(": ").append(ex.getMessage()).append("\n");
            }
        }

        String summary = "Імпорт завершено. Успішно: " + imported + ", помилок: " + failed;
        if (failed > 0) {
            summary += "\nДеталі помилок:\n" + report;
        }
        updateMessage(summary);
        return summary;
    }
}