package com.example.sistema.datos.dtos;

public class ImportError {

	private int row;
	private String message;

	public ImportError(int row, String message) {
		this.row = row;
		this.message = message;
	}

	public int getRow() {
		return row;
	}

	public String getMessage() {
		return message;
	}
}
