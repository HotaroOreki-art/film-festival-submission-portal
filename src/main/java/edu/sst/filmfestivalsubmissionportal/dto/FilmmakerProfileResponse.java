package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

public class FilmmakerProfileResponse {

	private Long id;
	private String name;
	private String email;
	private String bio;
	private List<String> genreTags;

	public FilmmakerProfileResponse() {
	}

	public FilmmakerProfileResponse(Long id, String name, String email, String bio, List<String> genreTags) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.bio = bio;
		this.genreTags = genreTags;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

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
