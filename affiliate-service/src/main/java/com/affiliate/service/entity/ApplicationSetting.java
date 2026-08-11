package com.affiliate.service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

// Uses a surrogate BIGINT id (fast internal joins) plus a separate public
// uuid, matching Media/MediaFolder/SettingGroup, so externally-facing APIs
// never expose sequential ids. settingValue/defaultValue are stored as plain
// text regardless of settingType - the type only tells the UI/validation
// layer how to render/validate the string (a conventional EAV-style
// settings table), and encrypted values are ciphertext in the same column
// (encryption/decryption is a service-layer concern, not Step 1).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "application_settings", uniqueConstraints = {
        @UniqueConstraint(name = "uk_application_settings_uuid", columnNames = "uuid"),
        @UniqueConstraint(name = "uk_application_settings_setting_key", columnNames = "setting_key")
})
public class ApplicationSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    @Builder.Default
    @Column(name = "uuid", nullable = false, updatable = false)
    private UUID uuid = UUID.randomUUID();

    // Grouping
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "setting_group_id", nullable = false)
    private SettingGroup settingGroup;

    // Identification
    @Column(name = "setting_key", nullable = false, length = 150)
    private String settingKey;

    @Column(name = "setting_label", nullable = false, length = 200)
    private String settingLabel;

    // Value
    @Column(name = "setting_value", columnDefinition = "TEXT")
    private String settingValue;

    @Column(name = "default_value", columnDefinition = "TEXT")
    private String defaultValue;

    // Type
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "setting_type", nullable = false, length = 20)
    private SettingType settingType = SettingType.TEXT;

    // Validation
    @Builder.Default
    @Column(name = "is_required", nullable = false)
    private boolean required = false;

    @Builder.Default
    @Column(name = "is_editable", nullable = false)
    private boolean editable = true;

    @Builder.Default
    @Column(name = "is_encrypted", nullable = false)
    private boolean encrypted = false;

    // UI
    @Column(name = "placeholder", length = 255)
    private String placeholder;

    @Column(name = "help_text", length = 500)
    private String helpText;

    @Builder.Default
    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    // Status
    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    // Audit
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ApplicationSetting that)) return false;
        return uuid != null && uuid.equals(that.uuid);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "ApplicationSetting{id=%s, uuid=%s, settingKey=%s}".formatted(id, uuid, settingKey);
    }
}
