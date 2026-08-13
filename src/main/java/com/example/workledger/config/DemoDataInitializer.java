package com.example.workledger.config;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.workledger.project.Project;
import com.example.workledger.project.ProjectRepository;
import com.example.workledger.project.ProjectStatus;

@Configuration
@ConditionalOnProperty(name = "app.demo-data.enabled", havingValue = "true")
public class DemoDataInitializer {

	@Bean
	CommandLineRunner loadDemoProjects(ProjectRepository projectRepository) {
		return args -> {
			if (projectRepository.count() > 0) {
				return;
			}

			projectRepository.save(new Project(
					"架空ECサイトの商品登録改善",
					"サンプル商事",
					ProjectStatus.ACTIVE,
					LocalDate.of(2026, 8, 1),
					LocalDate.of(2026, 8, 31),
					BigDecimal.valueOf(80_000),
					"商品登録フローを整理し、入力作業を効率化する架空案件です。"));

			projectRepository.save(new Project(
					"架空メディアのレポート自動化",
					"デモ制作会社",
					ProjectStatus.LEAD,
					LocalDate.of(2026, 8, 10),
					null,
					BigDecimal.valueOf(120_000),
					"月次集計の手作業を減らすための架空案件です。"));
		};
	}
}
