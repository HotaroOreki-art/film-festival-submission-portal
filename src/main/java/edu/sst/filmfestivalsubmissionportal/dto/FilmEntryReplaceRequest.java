package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class FilmEntryReplaceRequest {

	@NotBlank
	@Size(min = 2, max = 100)
	private String title;

	@NotBlank
	@Size(min = 5, max = 1000)
	private String synopsis;

	@NotNull
	@Size(max = 10)
	private List<@NotBlank @Size(min = 1, max = 40) String> tags;

	@NotNull
	@Positive
	private Long ownerId;

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = trim(title);
	}

	public String getSynopsis() {
		return synopsis;
	}

	public void setSynopsis(String synopsis) {
		this.synopsis = trim(synopsis);
	}

	public List<String> getTags() {
		return tags;
	}

	public void setTags(List<String> tags) {
		this.tags = trimTags(tags);
	}

	public Long getOwnerId() {
		return ownerId;
	}

	public void setOwnerId(Long ownerId) {
		this.ownerId = ownerId;
	}

	private String trim(String value) {
		return value == null ? null : value.trim();
	}

	private List<String> trimTags(List<String> tags) {
		if (tags == null) {
			return null;
		}
		List<String> trimmed = new ArrayList<>();
		for (String tag : tags) {
			trimmed.add(tag == null ? null : tag.trim());
		}
		return trimmed;
	}
}
