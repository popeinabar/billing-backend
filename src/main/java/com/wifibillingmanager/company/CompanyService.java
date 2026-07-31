package com.wifibillingmanager.company;

import com.wifibillingmanager.common.DuplicateResourceException;
import com.wifibillingmanager.common.ResourceNotFoundException;
import com.wifibillingmanager.storage.StorageService;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final StorageService storageService;

    public CompanyService(CompanyRepository companyRepository, StorageService storageService) {
        this.companyRepository = companyRepository;
        this.storageService = storageService;
    }

    public CompanyResponse getCompany() {
        return companyRepository.findAll()
                .stream()
                .findFirst()
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Company profile not found"));
    }

    public CompanyResponse createCompany(CompanyRequest request) {
        if (companyRepository.count() > 0) {
            throw new DuplicateResourceException("Company profile already exists");
        }

        Company company = new Company();
        applyRequest(company, request);
        return toResponse(companyRepository.save(company));
    }

    public CompanyResponse updateCompany(CompanyRequest request) {
        Company company = companyRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Company profile not found"));

        applyRequest(company, request);
        return toResponse(companyRepository.save(company));
    }

    public UploadLogoResponse uploadLogo(MultipartFile file) {
        Company company = getCompanyEntity();
        String path = storageService.saveImage(file, "logos", "company-logo");
        company.setLogoPath(path);
        companyRepository.save(company);
        return new UploadLogoResponse("Logo uploaded successfully", path);
    }

    public UploadQrResponse uploadQr(MultipartFile file) {
        Company company = getCompanyEntity();
        String path = storageService.saveImage(file, "qr", "company-qr");
        company.setQrCodePath(path);
        companyRepository.save(company);
        return new UploadQrResponse("QR code uploaded successfully", path);
    }

    public Company getCompanyEntity() {
        return companyRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Company profile not found"));
    }

    private void applyRequest(Company company, CompanyRequest request) {
        company.setCompanyName(request.companyName().trim());
        company.setGstNumber(request.gstNumber().trim());
        company.setPanNumber(request.panNumber().trim());
        company.setAddress(request.address().trim());
        company.setPhoneNumber(request.phoneNumber().trim());
        company.setEmail(request.email().trim());
        company.setWebsite(trimToNull(request.website()));
        company.setUpiId(trimToNull(request.upiId()));
        company.setBankName(trimToNull(request.bankName()));
        company.setAccountHolderName(trimToNull(request.accountHolderName()));
        company.setAccountNumber(trimToNull(request.accountNumber()));
        company.setIfscCode(trimToNull(request.ifscCode()));
        company.setInvoicePrefix(request.invoicePrefix().trim());
        company.setGstPercentage(request.gstPercentage());
        // logoPath and qrCodePath are managed exclusively by the upload endpoints — do not overwrite here
    }

    private CompanyResponse toResponse(Company company) {
        return new CompanyResponse(
                company.getId(),
                company.getCompanyName(),
                company.getGstNumber(),
                company.getPanNumber(),
                company.getAddress(),
                company.getPhoneNumber(),
                company.getEmail(),
                company.getWebsite(),
                company.getUpiId(),
                company.getBankName(),
                company.getAccountHolderName(),
                company.getAccountNumber(),
                company.getIfscCode(),
                company.getInvoicePrefix(),
                company.getGstPercentage(),
                company.getLogoPath(),
                company.getQrCodePath()
        );
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}
