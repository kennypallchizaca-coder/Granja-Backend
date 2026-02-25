package com.example.sistema.datos.utils;

import org.apache.commons.csv.CSVFormat;

public final class CsvUtils {

	private CsvUtils() {
	}

	public static CSVFormat formatWithHeader(String... headers) {
		return CSVFormat.DEFAULT.builder()
				.setHeader(headers)
				.setSkipHeaderRecord(true)
				.setTrim(true)
				.build();
	}

	public static String safe(String value) {
		return value == null ? "" : value;
	}
}
