package edu.sst.filmfestivalsubmissionportal.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

final class PageSupport {

	private PageSupport() {
	}

	static Pageable byId(int page, int size) {
		return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
	}

	static boolean first(long totalElements, boolean first) {
		return totalElements == 0 || first;
	}

	static boolean last(long totalElements, boolean last) {
		return totalElements == 0 || last;
	}
}
