package edu.sst.filmfestivalsubmissionportal.service;

import java.util.ArrayList;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPageResponse;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.exception.FilmEntryNotFoundException;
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
		entry.setTitle(request.getTitle());
		entry.setSynopsis(request.getSynopsis());
		entry.setTags(TagSupport.copyTags(request.getTags()));
		entry.setOwner(owner);
		return toResponse(entryRepository.save(entry));
	}

	@Transactional(readOnly = true)
	public FilmEntryPageResponse findAll(int page, int size) {
		return toPage(entryRepository.findAll(PageSupport.byId(page, size)));
	}

	@Transactional(readOnly = true)
	public FilmEntryResponse findById(Long id) {
		return toResponse(requireEntry(id));
	}

	public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request) {
		FilmEntry entry = requireEntry(id);
		FilmmakerProfile owner = profileService.requireProfile(request.getOwnerId());
		entry.setTitle(request.getTitle());
		entry.setSynopsis(request.getSynopsis());
		entry.setTags(TagSupport.copyTags(request.getTags()));
		entry.setOwner(owner);
		return toResponse(entryRepository.save(entry));
	}

	public FilmEntryResponse patch(Long id, FilmEntryPatchRequest request) {
		FilmEntry entry = requireEntry(id);
		if (request.isTitleSpecified()) {
			entry.setTitle(request.getTitle());
		}
		if (request.isSynopsisSpecified()) {
			entry.setSynopsis(request.getSynopsis());
		}
		if (request.isTagsSpecified()) {
			entry.setTags(TagSupport.copyTags(request.getTags()));
		}
		if (request.isOwnerIdSpecified()) {
			entry.setOwner(profileService.requireProfile(request.getOwnerId()));
		}
		return toResponse(entryRepository.save(entry));
	}

	@Transactional(readOnly = true)
	public FilmEntryPageResponse searchByTag(String tag, int page, int size) {
		return toPage(entryRepository.findDistinctByTag(TagSupport.requireSearchTag(tag), PageSupport.byId(page, size)));
	}

	@Transactional(readOnly = true)
	public FilmEntryPageResponse findByOwnerId(Long ownerId, int page, int size) {
		profileService.requireProfile(ownerId);
		return toPage(entryRepository.findByOwner_Id(ownerId, PageSupport.byId(page, size)));
	}

	private FilmEntry requireEntry(Long id) {
		return entryRepository.findById(id).orElseThrow(() -> new FilmEntryNotFoundException(id));
	}

	private FilmEntryPageResponse toPage(Page<FilmEntry> page) {
		return new FilmEntryPageResponse(
				page.getContent().stream().map(this::toResponse).toList(),
				page.getNumber(),
				page.getSize(),
				page.getTotalElements(),
				page.getTotalPages(),
				PageSupport.first(page.getTotalElements(), page.isFirst()),
				PageSupport.last(page.getTotalElements(), page.isLast()));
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
