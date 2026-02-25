package com.example.sistema.reportes.dtos;

import java.util.List;

public class MonthlyTrendResponse {

	private String from;
	private String to;
	private List<MonthlyTrendItem> items;

	public MonthlyTrendResponse(String from, String to, List<MonthlyTrendItem> items) {
		this.from = from;
		this.to = to;
		this.items = items;
	}

	public String getFrom() {
		return from;
	}

	public String getTo() {
		return to;
	}

	public List<MonthlyTrendItem> getItems() {
		return items;
	}
}
