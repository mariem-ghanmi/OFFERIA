// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;
import com.offeria.enums.ExchangeOfferStatus;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "exchange_offers")
public class ExchangeOffer extends BaseEntity {

    @Column(name = "owner_id", nullable = false)
    private Long ownerId;

    @Column(name = "offered_product_id", nullable = false)
    private Long offeredProductId;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "wanted_description", nullable = false)
    private String wantedDescription;

    @Column(name = "wanted_category_id")
    private Long wantedCategoryId;

    @Column(name = "governorate_id")
    private Long governorateId;

    @Column(name = "city_id")
    private Long cityId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ExchangeOfferStatus status = ExchangeOfferStatus.OPEN;

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
    public Long getOfferedProductId() { return offeredProductId; }
    public void setOfferedProductId(Long offeredProductId) { this.offeredProductId = offeredProductId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getWantedDescription() { return wantedDescription; }
    public void setWantedDescription(String wantedDescription) { this.wantedDescription = wantedDescription; }
    public Long getWantedCategoryId() { return wantedCategoryId; }
    public void setWantedCategoryId(Long wantedCategoryId) { this.wantedCategoryId = wantedCategoryId; }
    public Long getGovernorateId() { return governorateId; }
    public void setGovernorateId(Long governorateId) { this.governorateId = governorateId; }
    public Long getCityId() { return cityId; }
    public void setCityId(Long cityId) { this.cityId = cityId; }
    public ExchangeOfferStatus getStatus() { return status; }
    public void setStatus(ExchangeOfferStatus status) { this.status = status; }
}
