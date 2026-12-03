package com.wifibillingmanager.company;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import jakarta.validation.Valid;

import com.wifibillingmanager.storage.CloudinaryImages;
import com.wifibillingmanager.storage.InvalidFileException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/company")
public class CompanyController {

    private final CompanyService companyService;
    private final Path storageRoot;

    public CompanyController(
            CompanyService companyService,
            @Value("${app.storage.path}") String storagePath
    ) {
        this.companyService = companyService;
        this.storageRoot = Paths.get(storagePath).toAbsolutePath().normalize();
    }

    @GetMapping
    public ResponseEntity<CompanyResponse> getCompany() {
        return ResponseEntity.ok(companyService.getCompany());
    }

    @PostMapping
    public ResponseEntity<CompanyResponse> createCompany(@Valid @RequestBody CompanyRequest request) {
        return ResponseEntity
                .created(URI.create("/api/company"))
                .body(companyService.createCompany(request));
    }

    @PutMapping
    public ResponseEntity<CompanyResponse> updateCompany(@Valid @RequestBody CompanyRequest request) {
        return ResponseEntity.ok(companyService.updateCompany(request));
    }

    @PostMapping(value = "/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UploadLogoResponse> uploadLogo(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(companyService.uploadLogo(file));
    }

    @PostMapping(value = "/qr", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UploadQrResponse> uploadQr(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(companyService.uploadQr(file));
    }

    @GetMapping("/image")
    public ResponseEntity<byte[]> serveImage(@RequestParam String path) {
        try {
            if (CloudinaryImages.isDeliveryUrl(path)) {
                var company = companyService.getCompany();
                if (!path.equals(company.logoPath()) && !path.equals(company.qrCodePath())) {
                    return ResponseEntity.notFound().build();
                }
                var image = CloudinaryImages.load(path);
                if (image == null) {
                    return ResponseEntity.notFound().build();
                }
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(image.contentType()))
                        .body(image.bytes());
            }
            Path file = Paths.get(path).toAbsolutePath().normalize();
            if (!file.startsWith(storageRoot)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            if (!Files.exists(file)) {
                return ResponseEntity.notFound().build();
            }
            String contentType = Files.probeContentType(file);
            if (contentType == null) contentType = "image/png";
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(Files.readAllBytes(file));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @ExceptionHandler(InvalidFileException.class)
    public ResponseEntity<java.util.Map<String, String>> handleInvalidFile(InvalidFileException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(java.util.Map.of("message", ex.getMessage()));
    }
}
