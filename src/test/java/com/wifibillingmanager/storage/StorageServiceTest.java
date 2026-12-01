package com.wifibillingmanager.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

class StorageServiceTest {

    @TempDir
    Path tempDir;

    StorageService storageService;

    @BeforeEach
    void setUp() {
        storageService = new StorageService(tempDir.toString());
        storageService.init();
    }

    @Test
    void initCreatesRequiredDirectories() {
        assertThat(tempDir.resolve("logos")).isDirectory();
        assertThat(tempDir.resolve("qr")).isDirectory();
        assertThat(tempDir.resolve("invoices")).isDirectory();
    }

    @Test
    void saveLogoWritesFileAndReturnsPath() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file", "logo.png", "image/png", new byte[]{1, 2, 3}
        );

        String savedPath = storageService.saveImage(file, "logos", "company-logo");

        assertThat(savedPath).endsWith("company-logo.png");
        assertThat(Files.exists(Path.of(savedPath))).isTrue();
        assertThat(Files.readAllBytes(Path.of(savedPath))).isEqualTo(new byte[]{1, 2, 3});
    }

    @Test
    void saveQrWritesFileAndReturnsPath() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file", "qr.png", "image/png", new byte[]{4, 5, 6}
        );

        String savedPath = storageService.saveImage(file, "qr", "company-qr");

        assertThat(savedPath).endsWith("company-qr.png");
        assertThat(Files.exists(Path.of(savedPath))).isTrue();
    }

    @Test
    void overwriteExistingFileReplacesContent() throws IOException {
        MockMultipartFile first = new MockMultipartFile(
                "file", "logo.png", "image/png", new byte[]{1, 2, 3}
        );
        MockMultipartFile second = new MockMultipartFile(
                "file", "logo.png", "image/png", new byte[]{9, 8, 7}
        );

        String path = storageService.saveImage(first, "logos", "company-logo");
        storageService.saveImage(second, "logos", "company-logo");

        assertThat(Files.readAllBytes(Path.of(path))).isEqualTo(new byte[]{9, 8, 7});
    }

    @Test
    void rejectsInvalidContentType() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "doc.pdf", "application/pdf", new byte[]{1, 2, 3}
        );

        assertThatThrownBy(() -> storageService.saveImage(file, "logos", "company-logo"))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("PNG, JPG and JPEG");
    }

    @Test
    void rejectsInvalidExtension() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "logo.gif", "image/gif", new byte[]{1, 2, 3}
        );

        assertThatThrownBy(() -> storageService.saveImage(file, "logos", "company-logo"))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("PNG, JPG and JPEG");
    }

    @Test
    void acceptsImageAtSizeLimit() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "logo.png", "image/png", new byte[10 * 1024 * 1024]
        );

        storageService.validate(file);
    }

    @Test
    void rejectsOversizedFile() {
        byte[] bigContent = new byte[10 * 1024 * 1024 + 1];
        MockMultipartFile file = new MockMultipartFile(
                "file", "logo.png", "image/png", bigContent
        );

        assertThatThrownBy(() -> storageService.saveImage(file, "logos", "company-logo"))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("10 MB");
    }

    @Test
    void rejectsEmptyFile() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "logo.png", "image/png", new byte[0]
        );

        assertThatThrownBy(() -> storageService.saveImage(file, "logos", "company-logo"))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("empty");
    }
}
