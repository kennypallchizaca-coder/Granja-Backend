package com.example.sistema.usuarios.utils;

import java.util.Locale;

public final class UserUtils {

	private UserUtils() {
	}

	public static String normalizeEmail(String email) {
		if (email == null) {
			return null;
		}
		return email.trim().toLowerCase(Locale.ROOT);
	}
}
