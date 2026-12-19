package com.moyuarcade.app.catalog;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.moyuarcade.app.common.JsonbStringTypeHandler;

import java.time.OffsetDateTime;

@TableName(value = "moyu_games", autoResultMap = true)
public class GameEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String slug;
    private String name;
    private String category;
    @TableField(typeHandler = JsonbStringTypeHandler.class)
    private String tags;
    private String description;
    private String entryUrl;
    private String coverUrl;
    private String orientation;
    private Boolean mobileReady;
    private String playersMode;
    private String author;
    private String sourceUrl;
    private String license;
    private String licenseStatus;
    private Integer repoStars;
    private OffsetDateTime repoUpdatedAt;
    private Long playCount;
    private Integer likeCount;
    private String status;
    private Integer sortOrder;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getEntryUrl() { return entryUrl; }
    public void setEntryUrl(String entryUrl) { this.entryUrl = entryUrl; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public String getOrientation() { return orientation; }
    public void setOrientation(String orientation) { this.orientation = orientation; }
    public Boolean getMobileReady() { return mobileReady; }
    public void setMobileReady(Boolean mobileReady) { this.mobileReady = mobileReady; }
    public String getPlayersMode() { return playersMode; }
    public void setPlayersMode(String playersMode) { this.playersMode = playersMode; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }
    public String getLicense() { return license; }
    public void setLicense(String license) { this.license = license; }
    public String getLicenseStatus() { return licenseStatus; }
    public void setLicenseStatus(String licenseStatus) { this.licenseStatus = licenseStatus; }
    public Integer getRepoStars() { return repoStars; }
    public void setRepoStars(Integer repoStars) { this.repoStars = repoStars; }
    public OffsetDateTime getRepoUpdatedAt() { return repoUpdatedAt; }
    public void setRepoUpdatedAt(OffsetDateTime repoUpdatedAt) { this.repoUpdatedAt = repoUpdatedAt; }
    public Long getPlayCount() { return playCount; }
    public void setPlayCount(Long playCount) { this.playCount = playCount; }
    public Integer getLikeCount() { return likeCount; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
