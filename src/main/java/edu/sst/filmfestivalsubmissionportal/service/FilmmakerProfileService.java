package edu.sst.filmfestivalsubmissionportal.service;

import java.util.ArrayList;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePageResponse;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.exception.DuplicateFilmmakerProfileEmailException;
import edu.sst.filmfestivalsubmissionportal.exception.FilmmakerProfileNotFoundException;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;

@Service
@Transactional
public class FilmmakerProfileService {

	private final FilmmakerProfileRepository profileRepository;

	public FilmmakerProfileService(FilmmakerProfileRepository profileRepository) {
		this.profileRepository = profileRepository;
	}

	public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {
		ensureEmailAvailable(request.getEmail(), null);
		FilmmakerProfile profile = new FilmmakerProfile();
		profile.setName(request.getName());
		profile.setEmail(request.getEmail());
		profile.setBio(request.getBio());
		profile.setGenreTags(TagSupport.copyTags(request.getGenreTags()));
		return toResponse(save(profile));
	}

	@Transactional(readOnly = true)
	public FilmmakerProfilePageResponse findAll(int page, int size) {
		return toPage(profileRepository.findAll(PageSupport.byId(page, size)));
	}

	@Transactional(readOnly = true)
	public FilmmakerProfileResponse findById(Long id) {
		return toResponse(requireProfile(id));
	}

	public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
		FilmmakerProfile profile = requireProfile(id);
		ensureEmailAvailable(request.getEmail(), id);
		profile.setName(request.getName());
		profile.setEmail(request.getEmail());
		profile.setBio(request.getBio());
		profile.setGenreTags(TagSupport.copyTags(request.getGenreTags()));
		return toResponse(save(profile));
	}

	public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
		FilmmakerProfile profile = requireProfile(id);
		if (request.isNameSpecified()) {
			profile.setName(request.getName());
		}
		if (request.isEmailSpecified()) {
			ensureEmailAvailable(request.getEmail(), id);
			profile.setEmail(request.getEmail());
		}
		if (request.isBioSpecified()) {
			profile.setBio(request.getBio());
		}
		if (request.isGenreTagsSpecified()) {
			profile.setGenreTags(TagSupport.copyTags(request.getGenreTags()));
		}
		return toResponse(save(profile));
	}

	@Transactional(readOnly = true)
	public FilmmakerProfilePageResponse searchByTag(String tag, int page, int size) {
		return toPage(profileRepository.findDistinctByTag(TagSupport.requireSearchTag(tag), PageSupport.byId(page, size)));
	}

	FilmmakerProfile requireProfile(Long id) {
		return profileRepository.findById(id).orElseThrow(() -> new FilmmakerProfileNotFoundException(id));
	}

	private void ensureEmailAvailable(String email, Long currentId) {
		profileRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
			if (currentId == null || !existing.getId().equals(currentId)) {
				throw new DuplicateFilmmakerProfileEmailException(email);
			}
		});
	}

	private FilmmakerProfile save(FilmmakerProfile profile) {
		try {
			return profileRepository.save(profile);
		} catch (DataIntegrityViolationException ex) {
			throw new DuplicateFilmmakerProfileEmailException(profile.getEmail());
		}
	}

	private FilmmakerProfilePageResponse toPage(Page<FilmmakerProfile> page) {
		return new FilmmakerProfilePageResponse(
				page.getContent().stream().map(this::toResponse).toList(),
				page.getNumber(),
				page.getSize(),
				page.getTotalElements(),
				page.getTotalPages(),
				PageSupport.first(page.getTotalElements(), page.isFirst()),
				PageSupport.last(page.getTotalElements(), page.isLast()));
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
