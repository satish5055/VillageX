package com.villagex.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "product_categories", indexes = {
        @Index(name = "idx_category_ecosystem", columnList = "ecosystem_section")
})
public class ProductCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "slug", nullable = false, unique = true, length = 120)
    private String slug;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "ecosystem_section", length = 40)
    private String ecosystemSection = "GENERAL";

    @Column(name = "active")
    private Boolean active = Boolean.TRUE;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public ProductCategory() {
    }

    public ProductCategory(String name, String slug, String ecosystemSection, String description) {
        this.name = name;
        this.slug = slug;
        this.ecosystemSection = ecosystemSection;
        this.description = description;
        this.active = Boolean.TRUE;
    }

    @PrePersist
    protected void onCreate() {
        if (ecosystemSection == null || ecosystemSection.isBlank()) {
            ecosystemSection = "GENERAL";
        }
        if (active == null) {
            active = Boolean.TRUE;
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEcosystemSection() {
        return (ecosystemSection == null || ecosystemSection.isBlank()) ? "GENERAL" : ecosystemSection;
    }

    public void setEcosystemSection(String ecosystemSection) {
        this.ecosystemSection = ecosystemSection;
    }

    public boolean isActive() {
        return active == null || active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
