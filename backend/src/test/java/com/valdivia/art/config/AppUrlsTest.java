package com.valdivia.art.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class AppUrlsTest {

	private final AppUrls appUrls = new AppUrls("https://valdivia.co/");

	@Test
	void stripsTrailingSlashFromBaseUrl() {
		assertEquals("https://valdivia.co", appUrls.baseUrl());
	}

	@Test
	void prefixesSiteRelativePathsWithBaseUrl() {
		assertEquals("https://valdivia.co/media/abc.webp", appUrls.absolute("/media/abc.webp"));
	}

	@Test
	void leavesAbsoluteUrlsUntouched() {
		assertEquals("https://cdn.example.com/a.webp", appUrls.absolute("https://cdn.example.com/a.webp"));
	}

	@Test
	void passesNullThrough() {
		assertNull(appUrls.absolute(null));
	}
}
