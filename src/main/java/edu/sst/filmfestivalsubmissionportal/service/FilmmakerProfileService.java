package edu.sst.filmfestivalsubmissionportal.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;

@Service
@Transactional
public class FilmmakerProfileService {

	private final FilmmakerProfileRepository profileRepository;

	public FilmmakerProfileService(FilmmakerProfileRepository profileRepository) {
		this.profileRepository = profileRepository;
	}

	public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {
		String email = TagSupport.requireText(request.getEmail(), "email");
		ensureEmailAvailable(email, null);

		FilmmakerProfile profile = new FilmmakerProfile();
		profile.setName(TagSupport.requireText(request.getName(), "name"));
		profile.setEmail(email);
		profile.setBio(normalizeBio(request.getBio()));
		profile.setGenreTags(TagSupport.normalize(request.getGenreTags(), "genreTags"));
		return toResponse(profileRepository.save(profile));
	}

	@Transactional(readOnly = true)
	public List<FilmmakerProfileResponse> findAll() {
		return profileRepository.findAll().stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public FilmmakerProfileResponse findById(Long id) {
		return toResponse(requireProfile(id));
	}

	public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
		FilmmakerProfile profile = requireProfile(id);
		String email = TagSupport.requireText(request.getEmail(), "email");
		ensureEmailAvailable(email, id);

		profile.setName(TagSupport.requireText(request.getName(), "name"));
		profile.setEmail(email);
		profile.setBio(normalizeBio(request.getBio()));
		profile.setGenreTags(TagSupport.normalize(request.getGenreTags(), "genreTags"));
		return toResponse(profileRepository.save(profile));
	}

	public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
		FilmmakerProfile profile = requireProfile(id);

		if (request.isNameSpecified()) {
			profile.setName(TagSupport.requireText(request.getName(), "name"));
		}
		if (request.isEmailSpecified()) {
			String email = TagSupport.requireText(request.getEmail(), "email");
			ensureEmailAvailable(email, id);
			profile.setEmail(email);
		}
		if (request.isBioSpecified()) {
			profile.setBio(normalizeBio(request.getBio()));
		}
		if (request.isGenreTagsSpecified()) {
			profile.setGenreTags(TagSupport.normalize(request.getGenreTags(), "genreTags"));
		}
		return toResponse(profileRepository.save(profile));
	}

	@Transactional(readOnly = true)
	public List<FilmmakerProfileResponse> searchByTag(String tag) {
		return profileRepository.findDistinctByTag(TagSupport.requireSearchTag(tag)).stream()
				.map(this::toResponse)
				.toList();
	}

	FilmmakerProfile requireProfile(Long id) {
		return profileRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Filmmaker profile not found"));
	}

	private void ensureEmailAvailable(String email, Long currentId) {
		profileRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
			if (currentId == null || !existing.getId().equals(currentId)) {
				throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
			}
		});
	}

	private String normalizeBio(String bio) {
		if (bio == null) {
			return null;
		}
		String trimmed = bio.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

	private FilmmakerProfileResponse toResponse(FilmmakerProfile profile) {
		return new FilmmakerProfileResponse(
				profile.getId(),
				profile.getName(),
				profile.getEmail(),
				profile.getBio(),
				new ArrayList<>(profile.getGenreTags()));
	}
}
