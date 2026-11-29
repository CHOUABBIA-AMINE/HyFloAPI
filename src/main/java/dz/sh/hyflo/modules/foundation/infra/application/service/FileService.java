/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : FileService
 * @CreatedOn   : 11-25-2026
 * @UpdatedOn   : 11-25-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Foundation / Infra
 * @Package     : dz.sh.hyflo.modules.foundation.infra.application.service
 *
 * @Description : Declares the module-owned application service for File.
 */

package dz.sh.hyflo.modules.foundation.infra.application.service;

import dz.sh.hyflo.modules.foundation.infra.infrastructure.persistence.repository.FileRepository;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FileService {

    private final FileRepository fileRepository;

    public FileService(FileRepository fileRepository) {
        this.fileRepository = fileRepository;
    }

    public record VerifiedContent(long fileId, long size, String sha256) { }

    /** Verifies retained bytes for a file ID already scoped by its evidence owner. */
    @Transactional(readOnly = true, propagation = Propagation.MANDATORY)
    public VerifiedContent verifyContent(long fileId, String sha256, byte[] retainedBytes) {
        var file = fileRepository.findById(fileId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid retained evidence"));
        if (retainedBytes == null || retainedBytes.length == 0 || retainedBytes.length != file.getSizeBytes()
                || !digest(retainedBytes).equals(sha256)) {
            throw new IllegalArgumentException("Invalid retained evidence");
        }
        return new VerifiedContent(file.getId(), file.getSizeBytes(), sha256);
    }

    private static String digest(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException failure) {
            throw new IllegalStateException("SHA-256 unavailable", failure);
        }
    }
}
