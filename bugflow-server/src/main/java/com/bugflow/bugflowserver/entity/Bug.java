package com.bugflow.bugflowserver.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "bugs")
public class Bug {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Bug标题
    @NotBlank(message = "Bug标题不能为空")
    private String title;

    // Bug描述
    @NotBlank(message = "Bug描述不能为空")
    private String description;

    // 状态：待处理、处理中、已解决、关闭
    // 状态：待处理、处理中、已解决、关闭
    @NotNull(message = "状态不能为空")
    @Enumerated(EnumType.STRING)
    private BugStatus status;

    // 优先级：低、中、高
    @NotBlank(message = "优先级不能为空")
    private String priority;

    // 创建人

    private String creator;

    // 创建人ID
    private Long creatorId;

    // 创建时间
    private LocalDateTime createTime;

    // 处理人（旧字段，保留）
    private String handler;

    // 处理人ID
    private Long handlerId;

    private String type;

    private LocalDateTime updateTime;
    // 无参构造
    public Bug() {
    }

    @PrePersist//自动填补时间
    public void prePersist(){
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate(){
        this.updateTime = LocalDateTime.now();
    }

    // getter setter

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BugStatus getStatus() {
        return status;
    }

    public void setStatus(BugStatus status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getCreator() {
        return creator;
    }

    public Long getCreatorId() {
        return creatorId;

    }

    public void setCreatorId(Long creatorId) {

        this.creatorId = creatorId;

    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getHandler() {
        return handler;
    }

    public Long getHandlerId() {
        return handlerId;
    }

    public void setHandlerId(Long handlerId) {
        this.handlerId = handlerId;
    }

    public void setHandler(String handler) {
        this.handler = handler;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}