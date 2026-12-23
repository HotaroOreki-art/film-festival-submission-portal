package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class FilmmakerProfileReplaceRequest {

	@NotBlank
	@Size(min = 2, max = 100)
	private String name;

	@NotBlank
	@Email
	@Size(max = 254)
	private String email;

	@NotBlank
	@Size(min = 5, max = 1000)
	private String bio;

	@NotNull
	@Size(max = 10)
	private List<@NotBlank @Size(min = 1, max = 40) String> genreTags;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = trim(name);
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = trim(email);
	}

	public String getBio() {
		return bio;
	}

	public void setBio(String bio) {
		this.bio = trim(bio);
	}

	public List<String> getGenreTags() {
		return genreTags;
	}

	public void setGenreTags(List<String> genreTags) {
		this.genreTags = trimTags(genreTags);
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
