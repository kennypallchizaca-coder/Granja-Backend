package com.example.sistema.reportes.utils;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;

import com.example.sistema.common.exceptions.BadRequestException;

public final class ReportUtils {

	private ReportUtils() {
	}

	public static YearMonth parseMonth(String value) {
		try {
			return YearMonth.parse(value);
		} catch (DateTimeParseException ex) {
			throw new BadRequestException("Formato de mes invalido. Use YYYY-MM");
		}
	}
}
