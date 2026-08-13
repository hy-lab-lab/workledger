package com.example.workledger.project;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public class ProjectForm {

	@NotBlank(message = "案件名を入力してください")
	@Size(max = 100, message = "案件名は100文字以内で入力してください")
	private String name;

	@NotBlank(message = "取引先名を入力してください")
	@Size(max = 100, message = "取引先名は100文字以内で入力してください")
	private String clientName;

	@NotNull(message = "ステータスを選択してください")
	private ProjectStatus status = ProjectStatus.LEAD;

	@NotNull(message = "開始日を入力してください")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate startDate = LocalDate.now();

	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate dueDate;

	@NotNull(message = "報酬額を入力してください")
	@PositiveOrZero(message = "報酬額は0円以上で入力してください")
	@Digits(integer = 12, fraction = 0, message = "報酬額は12桁以内の整数で入力してください")
	private BigDecimal rewardAmount = BigDecimal.ZERO;

	@Size(max = 1000, message = "メモは1000文字以内で入力してください")
	private String description;

	public static ProjectForm from(Project project) {
		ProjectForm form = new ProjectForm();
		form.setName(project.getName());
		form.setClientName(project.getClientName());
		form.setStatus(project.getStatus());
		form.setStartDate(project.getStartDate());
		form.setDueDate(project.getDueDate());
		form.setRewardAmount(project.getRewardAmount());
		form.setDescription(project.getDescription());
		return form;
	}

	@AssertTrue(message = "期限は開始日以降の日付を入力してください")
	public boolean isDueDateOnOrAfterStartDate() {
		return startDate == null || dueDate == null || !dueDate.isBefore(startDate);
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
}
