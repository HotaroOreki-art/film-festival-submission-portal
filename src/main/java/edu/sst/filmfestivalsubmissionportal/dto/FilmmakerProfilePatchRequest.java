package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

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
		this.name = name;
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
		this.email = email;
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
		this.bio = bio;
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
		this.genreTags = genreTags;
		this.genreTagsSpecified = true;
	}

	@JsonIgnore
	public boolean isGenreTagsSpecified() {
		return genreTagsSpecified;
	}
}
