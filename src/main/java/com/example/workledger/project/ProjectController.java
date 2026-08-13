package com.example.workledger.project;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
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
		addFormOptions(model, false, null);
		return "projects/form";
	}

	@PostMapping("/projects")
	public String create(@Valid @ModelAttribute("projectForm") ProjectForm projectForm,
			BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			addFormOptions(model, false, null);
			return "projects/form";
		}

		Project project = projectService.create(projectForm);
		redirectAttributes.addFlashAttribute("successMessage", "案件を登録しました");
		return "redirect:/projects/" + project.getId();
	}

	@GetMapping("/projects/{id}")
	public String detail(@PathVariable Long id, Model model) {
		model.addAttribute("project", projectService.findById(id));
		return "projects/detail";
	}

	@GetMapping("/projects/{id}/edit")
	public String editProject(@PathVariable Long id, Model model) {
		Project project = projectService.findById(id);
		model.addAttribute("projectForm", ProjectForm.from(project));
		addFormOptions(model, true, id);
		return "projects/form";
	}

	@PostMapping("/projects/{id}")
	public String update(@PathVariable Long id,
			@Valid @ModelAttribute("projectForm") ProjectForm projectForm,
			BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			addFormOptions(model, true, id);
			return "projects/form";
		}

		projectService.update(id, projectForm);
		redirectAttributes.addFlashAttribute("successMessage", "案件を更新しました");
		return "redirect:/projects/" + id;
	}

	@PostMapping("/projects/{id}/delete")
	public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		projectService.delete(id);
		redirectAttributes.addFlashAttribute("successMessage", "案件を削除しました");
		return "redirect:/projects";
	}

	private void addFormOptions(Model model, boolean editing, Long projectId) {
		model.addAttribute("statuses", ProjectStatus.values());
		model.addAttribute("editing", editing);
		model.addAttribute("projectId", projectId);
	}
}
