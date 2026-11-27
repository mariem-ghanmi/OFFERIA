package com.offeria.service;

import com.offeria.config.AppProperties;
import com.offeria.entity.FileAsset;
import com.offeria.enums.FileAssetVisibility;
import com.offeria.exception.ApiException;
import com.offeria.repository.FileAssetRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Iterator;
import java.util.UUID;

/**
 * Stockage local sécurisé : type réel vérifié par signature (JPEG/PNG, PDF privé), taille et dimensions limitées,
 * noms aléatoires, ré-encodage des images (supprime EXIF/métadonnées), contrôle des chemins.
 * Aucun antivirus n'est intégré (voir RAPPORT_DE_LIVRAISON.md).
 */
@Service
public class FileStorageService {
    private final AppProperties props;
    private final FileAssetRepository repo;
    private Path base;

    public FileStorageService(AppProperties props, FileAssetRepository repo) {
        this.props = props;
        this.repo = repo;
    }

    @PostConstruct
    void init() throws IOException {
        base = Path.of(props.files().uploadDir()).toAbsolutePath().normalize();
        Files.createDirectories(base.resolve("public"));
        Files.createDirectories(base.resolve("private"));
    }

    public FileAsset store(MultipartFile file, Long ownerId, String purpose, FileAssetVisibility vis) {
        if (file == null || file.isEmpty()) throw ApiException.badRequest("Fichier vide.");
        if (file.getSize() > props.files().maxBytes()) throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "Fichier trop volumineux (5 Mo maximum).");
        if (ownerId != null && repo.countByOwnerId(ownerId) >= 1000) throw ApiException.conflict("Quota de fichiers atteint.");
        try {
            byte[] data = file.getBytes();
            String type = detect(data);
            byte[] out;
            String ext, contentType;
            if ("pdf".equals(type)) {
                if (vis != FileAssetVisibility.PRIVATE) throw ApiException.badRequest("Les PDF sont acceptés uniquement comme documents privés.");
                out = data; ext = "pdf"; contentType = "application/pdf";
            } else {
                out = reencode(data, type);
                ext = "jpeg".equals(type) ? "jpg" : "png";
                contentType = "jpeg".equals(type) ? "image/jpeg" : "image/png";
            }
            String stored = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            Path dir = base.resolve(vis.name().toLowerCase());
            Path target = dir.resolve(stored).normalize();
            if (!target.startsWith(dir)) throw ApiException.badRequest("Chemin invalide.");
            Files.write(target, out, StandardOpenOption.CREATE_NEW);
            FileAsset a = new FileAsset();
            a.setOwnerId(ownerId);
            a.setStoredName(stored);
            a.setOriginalName(sanitize(file.getOriginalFilename()));
            a.setContentType(contentType);
            a.setSizeBytes((long) out.length);
            a.setVisibility(vis);
            a.setPurpose(purpose == null ? "general" : purpose.replaceAll("[^a-zA-Z0-9_-]", "").substring(0, Math.min(40, purpose.replaceAll("[^a-zA-Z0-9_-]", "").length())));
            return repo.save(a);
        } catch (IOException e) {
            throw ApiException.badRequest("Fichier illisible.");
        }
    }

    public Path pathOf(FileAsset a) {
        Path dir = base.resolve(a.getVisibility().name().toLowerCase());
        Path p = dir.resolve(a.getStoredName()).normalize();
        if (!p.startsWith(dir)) throw ApiException.notFound("Fichier");
        return p;
    }

    public void delete(FileAsset a) {
        try { Files.deleteIfExists(pathOf(a)); } catch (IOException ignored) { /* suppression best-effort : la ligne en base est retirée */ }
        repo.delete(a);
    }

    static String detect(byte[] d) {
        if (d.length > 3 && (d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8 && (d[2] & 0xFF) == 0xFF) return "jpeg";
        if (d.length > 8 && (d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G' && d[4] == 0x0D && d[5] == 0x0A && d[6] == 0x1A && d[7] == 0x0A) return "png";
        if (d.length > 5 && d[0] == '%' && d[1] == 'P' && d[2] == 'D' && d[3] == 'F' && d[4] == '-') return "pdf";
        throw new ApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Format non autorisé (JPEG, PNG, ou PDF pour les documents privés).");
    }

    private byte[] reencode(byte[] data, String type) throws IOException {
        try (ImageInputStream iis = ImageIO.createImageInputStream(new ByteArrayInputStream(data))) {
            Iterator<ImageReader> it = ImageIO.getImageReaders(iis);
            if (!it.hasNext()) throw ApiException.badRequest("Image invalide.");
            ImageReader reader = it.next();
            reader.setInput(iis, true, true);
            long pixels = (long) reader.getWidth(0) * reader.getHeight(0);
            if (pixels > props.files().maxPixels()) throw ApiException.badRequest("Image trop grande en pixels.");
            BufferedImage img = reader.read(0);
            reader.dispose();
            if ("jpeg".equals(type) && img.getType() != BufferedImage.TYPE_INT_RGB) {
                BufferedImage rgb = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);
                rgb.createGraphics().drawImage(img, 0, 0, java.awt.Color.WHITE, null);
                img = rgb;
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            if (!ImageIO.write(img, "jpeg".equals(type) ? "jpg" : "png", bos)) throw ApiException.badRequest("Image invalide.");
            return bos.toByteArray();
        }
    }

    private static String sanitize(String name) {
        if (name == null) return null;
        String n = name.replaceAll("[\\p{Cntrl}/\\\\]", "_");
        return n.length() > 200 ? n.substring(0, 200) : n;
    }
}
