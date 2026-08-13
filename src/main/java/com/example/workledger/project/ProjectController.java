package com.example.workledger.project;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProjectController {

	private final ProjectService projectService;

	public ProjectController(ProjectService projectService) {
		this.projectService = projectService;
	}

	@GetMapping("/")
	public String home() {
		return "redirect:/projects";
	}

	@GetMapping("/projects")
	public String list(Model model) {
		List<Project> projects = projectService.findAll();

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

	@GetMapping("/projects/new")
	public String newProject(Model model) {
		model.addAttribute("projectForm", new ProjectForm());
		addFormOptions(model);
		return "projects/form";
	}

	@PostMapping("/projects")
	public String create(@Valid @ModelAttribute("projectForm") ProjectForm projectForm,
			BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			addFormOptions(model);
			return "projects/form";
		}

		projectService.create(projectForm);
		redirectAttributes.addFlashAttribute("successMessage", "案件を登録しました");
		return "redirect:/projects";
	}

	private void addFormOptions(Model model) {
		model.addAttribute("statuses", ProjectStatus.values());
	}
}
