package com.research.ai_research.document;

import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.tika.Tika;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
@RequiredArgsConstructor
public class DocumentValidator {
    private final LimitsProperties limitsProperties;
    private final Tika tika = new Tika();

    public record ValidatedUpload(
            SourceType sourceType,
            String mineType,
            Long sizeBytes,
            String checksumSha256
    ){}

    public ValidatedUpload validatedUpload(MultipartFile file) throws Exception {

        if (file.isEmpty()){
            throw new Exception("The uploaded file is empty");
        }

        if (file.getSize() > limitsProperties.maxFileBytes()) {
            throw new Exception("The uploaded file is too large");
        }

        if (!"pdf".equals(extensionOf(file.getOriginalFilename()))){
            throw new Exception("The uploaded file is not a PDF file");
        }

        String detectedMine = detectedMine(file);

        if (!"application/pdf".equals(detectedMine)) {
            throw new Exception("The file content doesn't match it extension");
        }

        assertReadablePdf(file);
        String checksum = sha256(file);

        return new ValidatedUpload(
                SourceType.PDF,
                detectedMine,
                file.getSize(),
                checksum
        );



        return null;
    }

    private String sha256(MultipartFile file) throws Exception {
        try (InputStream in = file.getInputStream()) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (DigestInputStream digestInputStream = new DigestInputStream(
                    in, digest
            )){
                digestInputStream.transferTo(OutputStream.nullOutputStream());
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (IOException | NoSuchAlgorithmException e) {
            throw new Exception("Could not read the uploaded file");
        }
    }

    private void assertReadablePdf(MultipartFile file) throws Exception {
        try {
            byte[] bytes = file.getBytes();
            try (PDDocument document = Loader.loadPDF(bytes)){

                if (document.isEncrypted()) {
                    throw new Exception("This pdf is password protected");
                }
                if (document.getNumberOfPages() > limitsProperties.maxPdfPages()){
                    throw new Exception("This pdf file has more than our max limit pages");
                }

            } catch (InvalidPasswordException e) {
                throw new Exception("This pdf is password protected");
            }

        } catch (IOException e) {
            throw new Exception("This pdf is password protected", e);
        }
    }

    private String detectedMine(MultipartFile file) throws Exception {
        try (InputStream in = file.getInputStream()) {
            return tika.detect(in, file.getOriginalFilename());
        } catch (Exception e) {
            throw new Exception("This file is not supported");
        }
    }

    private String extensionOf(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            return "";
        }
        return originalFilename
                .substring(originalFilename.lastIndexOf(".") + 1)
                .toLowerCase();

    }


}
