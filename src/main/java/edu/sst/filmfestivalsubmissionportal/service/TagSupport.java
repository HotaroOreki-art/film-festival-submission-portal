package edu.sst.filmfestivalsubmissionportal.service;

import java.util.ArrayList;
import java.util.List;

import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;

final class TagSupport {

	private TagSupport() {
	}

	static String requireSearchTag(String tag) {
		if (tag == null || tag.isBlank()) {
			throw new InvalidRequestException("tag is required");
		}
		String trimmed = tag.trim();
		if (trimmed.length() > 40) {
			throw new InvalidRequestException("tag must be 1 to 40 characters");
		}
		return trimmed;
	}

	static List<String> copyTags(List<String> tags) {
		return tags == null ? new ArrayList<>() : new ArrayList<>(tags);
	}
}
