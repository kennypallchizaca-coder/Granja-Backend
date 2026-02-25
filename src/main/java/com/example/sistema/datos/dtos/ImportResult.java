package com.example.sistema.datos.dtos;

import java.util.List;

public class ImportResult {

	private int total;
	private int success;
	private int failed;
	private List<ImportError> errors;

	public ImportResult(int total, int success, int failed, List<ImportError> errors) {
		this.total = total;
		this.success = success;
		this.failed = failed;
		this.errors = errors;
	}

	public int getTotal() {
		return total;
	}

	public int getSuccess() {
		return success;
	}

	public int getFailed() {
		return failed;
	}

	public List<ImportError> getErrors() {
		return errors;
	}
}
