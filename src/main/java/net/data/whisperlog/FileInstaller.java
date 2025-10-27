/**
 * The code of this mod element is always locked.
 *
 * You can register new events in this class too.
 *
 * If you want to make a plain independent class, create it using
 * Project Browser -> New... and make sure to make the class
 * outside net.data.whisperlog as this package is managed by MCreator.
 *
 * If you change workspace package, modid or prefix, you will need
 * to manually adapt this file to these changes or remake it.
 *
 * This class will be added in the mod root package.
*/
package net.data.whisperlog;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;

public class FileInstaller {

    public static Path installPythonExe() throws IOException {
        Path folder = Path.of("config", "whisperlog");

        if (!Files.exists(folder)) {
            Files.createDirectories(folder);
            System.out.println("[FileInstaller] Создана папка: " + folder.toAbsolutePath());
        }

        Path exePath = folder.resolve("my_script.exe");

        if (!Files.exists(exePath)) {
            try (InputStream in = FileInstaller.class.getResourceAsStream("/assets/whisperlog/my_script.exe")) {
                if (in == null) {
                    throw new IOException("Файл my_script.exe не найден в ресурсах!");
                }
                Files.copy(in, exePath, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("[FileInstaller] Скопирован my_script.exe в " + exePath.toAbsolutePath());
            }
        } else {
            System.out.println("[FileInstaller] Файл уже существует: " + exePath.toAbsolutePath());
        }

        return exePath;
    }
}
