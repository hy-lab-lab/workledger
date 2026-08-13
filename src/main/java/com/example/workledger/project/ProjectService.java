package com.example.workledger.project;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProjectService {

	private final ProjectRepository projectRepository;

	public ProjectService(ProjectRepository projectRepository) {
		this.projectRepository = projectRepository;
	}

	public List<Project> findAll() {
		return projectRepository.findAll(Sort.by(Sort.Direction.DESC, "updatedAt"));
	}

	@Transactional
	public Project create(ProjectForm form) {
		Project project = new Project(
				form.getName().trim(),
				form.getClientName().trim(),
				form.getStatus(),
				form.getStartDate(),
				form.getDueDate(),
				form.getRewardAmount(),
				normalizeOptionalText(form.getDescription()));
		return projectRepository.save(project);
	}

	private String normalizeOptionalText(String text) {
		return text == null || text.isBlank() ? null : text.trim();
	}
}
