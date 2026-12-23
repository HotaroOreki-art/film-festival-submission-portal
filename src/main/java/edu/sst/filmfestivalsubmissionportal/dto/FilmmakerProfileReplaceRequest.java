package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class FilmmakerProfileReplaceRequest {

	@NotBlank
	private String name;

	@NotBlank
	@Email
	private String email;

	private String bio;

	@NotNull
	private List<String> genreTags;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getBio() {
		return bio;
	}

	public void setBio(String bio) {
		this.bio = bio;
	}

	public List<String> getGenreTags() {
		return genreTags;
	}

	public void setGenreTags(List<String> genreTags) {
		this.genreTags = genreTags;
	}
}
