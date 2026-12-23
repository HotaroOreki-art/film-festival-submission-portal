package edu.sst.filmfestivalsubmissionportal.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class TagSupport {

	private TagSupport() {
	}

	static String requireSearchTag(String tag) {
		if (tag == null || tag.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tag is required");
		}
		return tag.trim();
	}

	static List<String> normalize(List<String> tags, String fieldName) {
		if (tags == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required");
		}
		List<String> normalized = new ArrayList<>();
		for (String tag : tags) {
			if (tag == null || tag.isBlank()) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must contain non-blank values");
			}
			normalized.add(tag.trim());
		}
		return normalized;
	}

	static String requireText(String value, String fieldName) {
		if (value == null || value.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required");
		}
		return value.trim();
	}
}
