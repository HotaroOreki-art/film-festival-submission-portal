package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class FilmEntryPatchRequest {

	private String title;
	private boolean titleSpecified;

	private String synopsis;
	private boolean synopsisSpecified;

	private List<String> tags;
	private boolean tagsSpecified;

	private Long ownerId;
	private boolean ownerIdSpecified;

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
		this.titleSpecified = true;
	}

	@JsonIgnore
	public boolean isTitleSpecified() {
		return titleSpecified;
	}

	public String getSynopsis() {
		return synopsis;
	}

	public void setSynopsis(String synopsis) {
		this.synopsis = synopsis;
		this.synopsisSpecified = true;
	}

	@JsonIgnore
	public boolean isSynopsisSpecified() {
		return synopsisSpecified;
	}

	public List<String> getTags() {
		return tags;
	}

	public void setTags(List<String> tags) {
		this.tags = tags;
		this.tagsSpecified = true;
	}

	@JsonIgnore
	public boolean isTagsSpecified() {
		return tagsSpecified;
	}

	public Long getOwnerId() {
		return ownerId;
	}

	public void setOwnerId(Long ownerId) {
		this.ownerId = ownerId;
		this.ownerIdSpecified = true;
	}

	@JsonIgnore
	public boolean isOwnerIdSpecified() {
		return ownerIdSpecified;
	}
}
