package edu.sst.filmfestivalsubmissionportal.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "filmmaker_profiles")
public class FilmmakerProfile {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 100)
	private String name;

	@Column(nullable = false, unique = true, length = 254)
	private String email;

	@Column(nullable = false, length = 1000)
	private String bio;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "filmmaker_profile_genre_tags", joinColumns = @JoinColumn(name = "profile_id"))
	@Column(name = "genre_tag", nullable = false)
	private List<String> genreTags = new ArrayList<>();

	@OneToMany(mappedBy = "owner")
	private List<FilmEntry> listings = new ArrayList<>();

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

	public List<FilmEntry> getListings() {
		return listings;
	}

	public void setListings(List<FilmEntry> listings) {
		this.listings = listings;
	}
}
