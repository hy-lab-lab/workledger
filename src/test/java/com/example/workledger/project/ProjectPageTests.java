package com.example.workledger.project;

import static org.hamcrest.Matchers.containsString;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ProjectPageTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ProjectRepository projectRepository;

	private Long existingProjectId;

	@BeforeEach
	void setUp() {
		projectRepository.deleteAll();
		Project project = projectRepository.save(new Project(
				"テスト用の架空案件",
				"テスト取引先",
				ProjectStatus.ACTIVE,
				LocalDate.of(2026, 8, 1),
				LocalDate.of(2026, 8, 31),
				BigDecimal.valueOf(50_000),
				"画面テスト用データ"));
		existingProjectId = project.getId();
	}

	@Test
	void rootRedirectsToProjectList() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/projects"));
	}

	@Test
	void healthEndpointReportsUp() throws Exception {
		mockMvc.perform(get("/actuator/health"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("\"status\":\"UP\"")));
	}

	@Test
	void projectListRendersDatabaseData() throws Exception {
		mockMvc.perform(get("/projects"))
				.andExpect(status().isOk())
				.andExpect(view().name("projects/list"))
				.andExpect(content().string(containsString("案件の状況と報酬を、ひと目で。")))
				.andExpect(content().string(containsString("テスト用の架空案件")))
				.andExpect(content().string(containsString("50,000")));
	}

	@Test
	void validProjectCanBeCreated() throws Exception {
		mockMvc.perform(post("/projects")
				.param("name", "新しい架空案件")
				.param("clientName", "架空クライアント")
				.param("status", "LEAD")
				.param("startDate", "2026-08-13")
				.param("dueDate", "2026-09-30")
				.param("rewardAmount", "75000")
				.param("description", "登録テスト"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("/projects/*"));

		assertThat(projectRepository.findAll())
				.extracting(Project::getName)
				.contains("新しい架空案件");
	}

	@Test
	void invalidProjectShowsValidationErrorsAndIsNotSaved() throws Exception {
		long countBeforeRequest = projectRepository.count();

		mockMvc.perform(post("/projects")
				.param("name", "")
				.param("clientName", "")
				.param("status", "LEAD")
				.param("startDate", "2026-08-13")
				.param("dueDate", "2026-08-01")
				.param("rewardAmount", "-1"))
				.andExpect(status().isOk())
				.andExpect(view().name("projects/form"))
				.andExpect(content().string(containsString("案件名を入力してください")))
				.andExpect(content().string(containsString("報酬額は0円以上で入力してください")))
				.andExpect(content().string(containsString("期限は開始日以降の日付を入力してください")));

		assertThat(projectRepository.count()).isEqualTo(countBeforeRequest);
	}

	@Test
	void projectDetailRendersSelectedProject() throws Exception {
		mockMvc.perform(get("/projects/{id}", existingProjectId))
				.andExpect(status().isOk())
				.andExpect(view().name("projects/detail"))
				.andExpect(content().string(containsString("テスト用の架空案件")))
				.andExpect(content().string(containsString("画面テスト用データ")));
	}

	@Test
	void projectCanBeUpdated() throws Exception {
		mockMvc.perform(post("/projects/{id}", existingProjectId)
				.param("name", "更新後の架空案件")
				.param("clientName", "更新後の取引先")
				.param("status", "COMPLETED")
				.param("startDate", "2026-08-01")
				.param("dueDate", "2026-08-31")
				.param("rewardAmount", "90000")
				.param("description", "更新済み"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/projects/" + existingProjectId));

		Project updatedProject = projectRepository.findById(existingProjectId).orElseThrow();
		assertThat(updatedProject.getName()).isEqualTo("更新後の架空案件");
		assertThat(updatedProject.getStatus()).isEqualTo(ProjectStatus.COMPLETED);
		assertThat(updatedProject.getRewardAmount()).isEqualByComparingTo("90000");
	}

	@Test
	void projectCanBeDeleted() throws Exception {
		mockMvc.perform(post("/projects/{id}/delete", existingProjectId))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/projects"));

		assertThat(projectRepository.existsById(existingProjectId)).isFalse();
	}

	@Test
	void missingProjectReturnsNotFound() throws Exception {
		mockMvc.perform(get("/projects/{id}", Long.MAX_VALUE))
				.andExpect(status().isNotFound());
	}
}
