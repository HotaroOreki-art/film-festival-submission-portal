package edu.sst.filmfestivalsubmissionportal.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;

@Service
@Transactional
public class FilmEntryService {

	private final FilmEntryRepository entryRepository;
	private final FilmmakerProfileService profileService;

	public FilmEntryService(FilmEntryRepository entryRepository, FilmmakerProfileService profileService) {
		this.entryRepository = entryRepository;
		this.profileService = profileService;
	}

	public FilmEntryResponse create(FilmEntryCreateRequest request) {
		FilmmakerProfile owner = profileService.requireProfile(request.getOwnerId());
		FilmEntry entry = new FilmEntry();
		entry.setTitle(TagSupport.requireText(request.getTitle(), "title"));
		entry.setSynopsis(TagSupport.requireText(request.getSynopsis(), "synopsis"));
		entry.setTags(TagSupport.normalize(request.getTags(), "tags"));
		entry.setOwner(owner);
		return toResponse(entryRepository.save(entry));
	}

	@Transactional(readOnly = true)
	public List<FilmEntryResponse> findAll() {
		return entryRepository.findAll().stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public FilmEntryResponse findById(Long id) {
		return toResponse(requireEntry(id));
	}

	public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request) {
		FilmEntry entry = requireEntry(id);
		FilmmakerProfile owner = profileService.requireProfile(request.getOwnerId());
		entry.setTitle(TagSupport.requireText(request.getTitle(), "title"));
		entry.setSynopsis(TagSupport.requireText(request.getSynopsis(), "synopsis"));
		entry.setTags(TagSupport.normalize(request.getTags(), "tags"));
		entry.setOwner(owner);
		return toResponse(entryRepository.save(entry));
	}

	public FilmEntryResponse patch(Long id, FilmEntryPatchRequest request) {
		FilmEntry entry = requireEntry(id);
		if (request.isTitleSpecified()) {
			entry.setTitle(TagSupport.requireText(request.getTitle(), "title"));
		}
		if (request.isSynopsisSpecified()) {
			entry.setSynopsis(TagSupport.requireText(request.getSynopsis(), "synopsis"));
		}
		if (request.isTagsSpecified()) {
			entry.setTags(TagSupport.normalize(request.getTags(), "tags"));
		}
		if (request.isOwnerIdSpecified()) {
			if (request.getOwnerId() == null) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
			}
			entry.setOwner(profileService.requireProfile(request.getOwnerId()));
		}
		return toResponse(entryRepository.save(entry));
	}

	@Transactional(readOnly = true)
	public List<FilmEntryResponse> searchByTag(String tag) {
		return entryRepository.findDistinctByTag(TagSupport.requireSearchTag(tag)).stream()
				.map(this::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<FilmEntryResponse> findByOwnerId(Long ownerId) {
		profileService.requireProfile(ownerId);
		return entryRepository.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
	}

	private FilmEntry requireEntry(Long id) {
		return entryRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Film listing not found"));
	}

	private FilmEntryResponse toResponse(FilmEntry entry) {
		return new FilmEntryResponse(
				entry.getId(),
				entry.getTitle(),
				entry.getSynopsis(),
				new ArrayList<>(entry.getTags()),
				entry.getOwner().getId());
	}
}
