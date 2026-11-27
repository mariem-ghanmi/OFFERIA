// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;
import com.offeria.enums.FileAssetVisibility;

@Entity
@Table(name = "file_assets")
public class FileAsset extends BaseEntity {

    @Column(name = "owner_id")
    private Long ownerId;

    @Column(name = "stored_name", nullable = false, length = 80)
    private String storedName;

    @Column(name = "original_name", length = 200)
    private String originalName;

    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private Long sizeBytes;

    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", nullable = false, length = 30)
    private FileAssetVisibility visibility;

    @Column(name = "purpose", length = 40)
    private String purpose;

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
    public String getStoredName() { return storedName; }
    public void setStoredName(String storedName) { this.storedName = storedName; }
    public String getOriginalName() { return originalName; }
    public void setOriginalName(String originalName) { this.originalName = originalName; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public Long getSizeBytes() { return sizeBytes; }
    public void setSizeBytes(Long sizeBytes) { this.sizeBytes = sizeBytes; }
    public FileAssetVisibility getVisibility() { return visibility; }
    public void setVisibility(FileAssetVisibility visibility) { this.visibility = visibility; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
}
