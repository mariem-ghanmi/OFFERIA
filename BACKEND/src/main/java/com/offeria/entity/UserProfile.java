// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;
import com.offeria.enums.UserProfileProfileVisibility;
import java.time.LocalDate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "user_profiles")
public class UserProfile extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "avatar_file_id")
    private Long avatarFileId;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "bio")
    private String bio;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "governorate_id")
    private Long governorateId;

    @Column(name = "city_id")
    private Long cityId;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "show_phone", nullable = false)
    private Boolean showPhone = Boolean.FALSE;

    @Column(name = "show_email", nullable = false)
    private Boolean showEmail = Boolean.FALSE;

    @Enumerated(EnumType.STRING)
    @Column(name = "profile_visibility", nullable = false, length = 30)
    private UserProfileProfileVisibility profileVisibility = UserProfileProfileVisibility.PUBLIC;

    @Column(name = "locale", nullable = false, length = 10)
    private String locale = "fr";

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getAvatarFileId() { return avatarFileId; }
    public void setAvatarFileId(Long avatarFileId) { this.avatarFileId = avatarFileId; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Long getGovernorateId() { return governorateId; }
    public void setGovernorateId(Long governorateId) { this.governorateId = governorateId; }
    public Long getCityId() { return cityId; }
    public void setCityId(Long cityId) { this.cityId = cityId; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public Boolean getShowPhone() { return showPhone; }
    public void setShowPhone(Boolean showPhone) { this.showPhone = showPhone; }
    public Boolean getShowEmail() { return showEmail; }
    public void setShowEmail(Boolean showEmail) { this.showEmail = showEmail; }
    public UserProfileProfileVisibility getProfileVisibility() { return profileVisibility; }
    public void setProfileVisibility(UserProfileProfileVisibility profileVisibility) { this.profileVisibility = profileVisibility; }
    public String getLocale() { return locale; }
    public void setLocale(String locale) { this.locale = locale; }
}
