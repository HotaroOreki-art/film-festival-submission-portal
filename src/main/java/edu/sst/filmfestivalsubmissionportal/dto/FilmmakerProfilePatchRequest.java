package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@ValidFilmmakerProfilePatch
public class FilmmakerProfilePatchRequest {

	private String name;
	private boolean nameSpecified;

	private String email;
	private boolean emailSpecified;

	private String bio;
	private boolean bioSpecified;

	private List<String> genreTags;
	private boolean genreTagsSpecified;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name == null ? null : name.trim();
		this.nameSpecified = true;
	}

	@JsonIgnore
	public boolean isNameSpecified() {
		return nameSpecified;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email == null ? null : email.trim();
		this.emailSpecified = true;
	}

	@JsonIgnore
	public boolean isEmailSpecified() {
		return emailSpecified;
	}

	public String getBio() {
		return bio;
	}

	public void setBio(String bio) {
		this.bio = bio == null ? null : bio.trim();
		this.bioSpecified = true;
	}

	@JsonIgnore
	public boolean isBioSpecified() {
		return bioSpecified;
	}

	public List<String> getGenreTags() {
		return genreTags;
	}

	public void setGenreTags(List<String> genreTags) {
		this.genreTags = trimTags(genreTags);
		this.genreTagsSpecified = true;
	}

	@JsonIgnore
	public boolean isGenreTagsSpecified() {
		return genreTagsSpecified;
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
