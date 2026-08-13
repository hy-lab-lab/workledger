package com.example.workledger.project;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "projects")
public class Project {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "案件名を入力してください")
	@Size(max = 100, message = "案件名は100文字以内で入力してください")
	@Column(nullable = false, length = 100)
	private String name;

	@NotBlank(message = "取引先名を入力してください")
	@Size(max = 100, message = "取引先名は100文字以内で入力してください")
	@Column(nullable = false, length = 100)
	private String clientName;

	@NotNull(message = "ステータスを選択してください")
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private ProjectStatus status = ProjectStatus.LEAD;

	@NotNull(message = "開始日を入力してください")
	@Column(nullable = false)
	private LocalDate startDate;

	private LocalDate dueDate;

	@NotNull(message = "報酬額を入力してください")
	@PositiveOrZero(message = "報酬額は0円以上で入力してください")
	@Column(nullable = false, precision = 12, scale = 0)
	private BigDecimal rewardAmount = BigDecimal.ZERO;

	@Size(max = 1000, message = "メモは1000文字以内で入力してください")
	@Column(length = 1000)
	private String description;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	protected Project() {
	}

	public Project(String name, String clientName, ProjectStatus status, LocalDate startDate,
			LocalDate dueDate, BigDecimal rewardAmount, String description) {
		this.name = name;
		this.clientName = clientName;
		this.status = status;
		this.startDate = startDate;
		this.dueDate = dueDate;
		this.rewardAmount = rewardAmount;
		this.description = description;
	}

	@PrePersist
	void onCreate() {
		Instant now = Instant.now();
		createdAt = now;
		updatedAt = now;
	}

	@PreUpdate
	void onUpdate() {
		updatedAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getClientName() {
		return clientName;
	}

	public void setClientName(String clientName) {
		this.clientName = clientName;
	}

	public ProjectStatus getStatus() {
		return status;
	}

	public void setStatus(ProjectStatus status) {
		this.status = status;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public void setDueDate(LocalDate dueDate) {
		this.dueDate = dueDate;
	}

	public BigDecimal getRewardAmount() {
		return rewardAmount;
	}

	public void setRewardAmount(BigDecimal rewardAmount) {
		this.rewardAmount = rewardAmount;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}
}
