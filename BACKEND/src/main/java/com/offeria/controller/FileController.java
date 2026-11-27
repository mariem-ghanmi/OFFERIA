package com.offeria.controller;

import com.offeria.entity.FileAsset;
import com.offeria.enums.FileAssetVisibility;
import com.offeria.exception.ApiException;
import com.offeria.repository.FileAssetRepository;
import com.offeria.security.AuthUser;
import com.offeria.service.FileStorageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/files")
@Tag(name = "Fichiers")
public class FileController {
    public record FileDto(Long id, String url, String contentType, Long size, String visibility) {}

    private final FileStorageService storage;
    private final FileAssetRepository repo;

    public FileController(FileStorageService storage, FileAssetRepository repo) {
        this.storage = storage;
        this.repo = repo;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public FileDto upload(@RequestPart("file") MultipartFile file, @RequestParam(defaultValue = "general") String purpose,
                          @RequestParam(defaultValue = "PUBLIC") String visibility, @AuthenticationPrincipal AuthUser user) {
        if (user == null) throw ApiException.unauthorized("Authentification requise.");
        FileAssetVisibility v;
        try { v = FileAssetVisibility.valueOf(visibility.toUpperCase()); } catch (IllegalArgumentException e) { throw ApiException.badRequest("Visibilité invalide."); }
        FileAsset a = storage.store(file, user.id(), purpose, v);
        return dto(a);
    }

    @GetMapping("/{storedName}")
    public ResponseEntity<Resource> download(@PathVariable String storedName, @AuthenticationPrincipal AuthUser user) {
        // Le Front-End demande /api/files/{id numérique} ; l'URL par nom stocké reste acceptée.
        boolean numeric = storedName.length() <= 18 && storedName.chars().allMatch(Character::isDigit);
        FileAsset a = (numeric ? repo.findById(Long.valueOf(storedName)) : repo.findByStoredName(storedName))
                .orElseThrow(() -> ApiException.notFound("Fichier"));
        if (a.getVisibility() == FileAssetVisibility.PRIVATE) {
            if (user == null || !(user.isAdmin() || user.id().equals(a.getOwnerId()))) throw ApiException.notFound("Fichier");
        }
        Resource res = new FileSystemResource(storage.pathOf(a));
        if (!res.exists()) throw ApiException.notFound("Fichier");
        boolean pdf = a.getContentType().equals("application/pdf");
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.parseMediaType(a.getContentType()));
        h.set("X-Content-Type-Options", "nosniff");
        h.setContentDisposition((pdf ? ContentDisposition.attachment() : ContentDisposition.inline()).filename(a.getStoredName()).build());
        h.setCacheControl(a.getVisibility() == FileAssetVisibility.PUBLIC
                ? CacheControl.maxAge(7, TimeUnit.DAYS).cachePublic() : CacheControl.noStore());
        return new ResponseEntity<>(res, h, HttpStatus.OK);
    }

    @GetMapping("/mine")
    public java.util.List<FileDto> mine(@RequestParam(required = false) String purpose, @AuthenticationPrincipal AuthUser user) {
        if (user == null) throw ApiException.unauthorized("Authentification requise.");
        return repo.findByOwnerIdOrderByCreatedAtDesc(user.id()).stream()
                .filter(f -> purpose == null || purpose.equals(f.getPurpose())).limit(200).map(this::dto).toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {
        FileAsset a = repo.findById(id).orElseThrow(() -> ApiException.notFound("Fichier"));
        if (!user.isAdmin() && !user.id().equals(a.getOwnerId())) throw ApiException.notFound("Fichier");
        storage.delete(a);
    }

    private FileDto dto(FileAsset a) {
        return new FileDto(a.getId(), "/api/files/" + a.getStoredName(), a.getContentType(), a.getSizeBytes(), a.getVisibility().name());
    }
}
