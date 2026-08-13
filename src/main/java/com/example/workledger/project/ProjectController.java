package com.example.workledger.project;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProjectController {

	private final ProjectRepository projectRepository;

	public ProjectController(ProjectRepository projectRepository) {
		this.projectRepository = projectRepository;
	}

	@GetMapping("/")
	public String home() {
		return "redirect:/projects";
	}

	@GetMapping("/projects")
	public String list(Model model) {
		List<Project> projects = projectRepository.findAll(Sort.by(Sort.Direction.DESC, "updatedAt"));

		long activeCount = projects.stream()
				.filter(project -> project.getStatus() == ProjectStatus.ACTIVE)
				.count();
		long completedCount = projects.stream()
				.filter(project -> project.getStatus() == ProjectStatus.COMPLETED)
				.count();
		BigDecimal rewardTotal = projects.stream()
				.map(Project::getRewardAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		model.addAttribute("projects", projects);
		model.addAttribute("activeCount", activeCount);
		model.addAttribute("completedCount", completedCount);
		model.addAttribute("rewardTotal", rewardTotal);
		return "projects/list";
	}
}
