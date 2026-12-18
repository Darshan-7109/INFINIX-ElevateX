package com.example.edupath.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(
    name = "dsa_topic_targets",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "topic"})
)
public class DsaTopicTarget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "target_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "topic", nullable = false, length = 50)
    private DsaTopic topic;

    @NotNull
    @Min(1)
    @Max(500)
    @Column(name = "target_count", nullable = false)
    private Integer targetCount;

    public DsaTopicTarget() {
    }

    public DsaTopicTarget(User user, DsaTopic topic, Integer targetCount) {
        this.user = user;
        this.topic = topic;
        this.targetCount = targetCount;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public DsaTopic getTopic() { return topic; }
    public void setTopic(DsaTopic topic) { this.topic = topic; }
    public Integer getTargetCount() { return targetCount; }
    public void setTargetCount(Integer targetCount) { this.targetCount = targetCount; }
}
