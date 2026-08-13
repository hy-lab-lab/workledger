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

	public Project findById(Long id) {
		return projectRepository.findById(id)
				.orElseThrow(() -> new ProjectNotFoundException(id));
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

	@Transactional
	public Project update(Long id, ProjectForm form) {
		Project project = findById(id);
		project.setName(form.getName().trim());
		project.setClientName(form.getClientName().trim());
		project.setStatus(form.getStatus());
		project.setStartDate(form.getStartDate());
		project.setDueDate(form.getDueDate());
		project.setRewardAmount(form.getRewardAmount());
		project.setDescription(normalizeOptionalText(form.getDescription()));
		return projectRepository.save(project);
	}

	@Transactional
	public void delete(Long id) {
		Project project = findById(id);
		projectRepository.delete(project);
	}

	private String normalizeOptionalText(String text) {
		return text == null || text.isBlank() ? null : text.trim();
	}
}
