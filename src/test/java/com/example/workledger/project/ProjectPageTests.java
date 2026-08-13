package com.example.workledger.project;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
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

	@BeforeEach
	void setUp() {
		projectRepository.deleteAll();
		projectRepository.save(new Project(
				"テスト用の架空案件",
				"テスト取引先",
				ProjectStatus.ACTIVE,
				LocalDate.of(2026, 8, 1),
				LocalDate.of(2026, 8, 31),
				BigDecimal.valueOf(50_000),
				"画面テスト用データ"));
	}

	@Test
	void rootRedirectsToProjectList() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/projects"));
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
}
