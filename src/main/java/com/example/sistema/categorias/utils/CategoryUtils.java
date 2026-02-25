package com.example.sistema.categorias.utils;

public final class CategoryUtils {

	private CategoryUtils() {
	}

	public static String normalizeName(String name) {
		if (name == null) {
			return null;
		}
		return name.trim();
	}
}
