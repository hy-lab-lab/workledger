package com.example.workledger.project;

public enum ProjectStatus {

	LEAD("相談中", "lead"),
	ACTIVE("進行中", "active"),
	ON_HOLD("保留", "on-hold"),
	COMPLETED("完了", "completed");

	private final String label;
	private final String cssClass;

	ProjectStatus(String label, String cssClass) {
		this.label = label;
		this.cssClass = cssClass;
	}

	public String getLabel() {
		return label;
	}

	public String getCssClass() {
		return cssClass;
	}
}
