package net.data.whisperlog;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.*;

public class PythonExecutor {

    // Запускает exe с двумя аргументами
    public static String runPythonExe(String arg1, String arg2) throws IOException, InterruptedException {
        Path exePath = Path.of("config", "whisperlog", "my_script.exe");

        if (!Files.exists(exePath)) {
            throw new IOException("Файл не найден: " + exePath.toAbsolutePath());
        }

        String[] command = { exePath.toString(), arg1, arg2 };

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);
        Process process = builder.start();

        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }

        int exitCode = process.waitFor();
        System.out.println("[PythonExecutor] Завершено с кодом: " + exitCode);
        return output.toString().trim();
    }
}