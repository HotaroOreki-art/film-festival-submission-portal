package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class FilmEntryPatchRequestValidator implements ConstraintValidator<ValidFilmEntryPatch, FilmEntryPatchRequest> {

	@Override
	public boolean isValid(FilmEntryPatchRequest request, ConstraintValidatorContext context) {
		if (request == null) {
			return true;
		}
		context.disableDefaultConstraintViolation();
		boolean valid = true;
		if (request.isTitleSpecified()) {
			valid &= checkText(context, "title", request.getTitle(), 2, 100);
		}
		if (request.isSynopsisSpecified()) {
			valid &= checkText(context, "synopsis", request.getSynopsis(), 5, 1000);
		}
		if (request.isTagsSpecified()) {
			valid &= checkTags(context, request.getTags());
		}
		if (request.isOwnerIdSpecified()) {
			if (request.getOwnerId() == null || request.getOwnerId() <= 0) {
				add(context, "ownerId", "ownerId must be a positive integer");
				valid = false;
			}
		}
		return valid;
	}

	private boolean checkText(ConstraintValidatorContext context, String field, String value, int min, int max) {
		if (value == null || value.isBlank()) {
			add(context, field, field + " is required");
			return false;
		}
		String trimmed = value.trim();
		if (trimmed.length() < min || trimmed.length() > max) {
			add(context, field, field + " must be " + min + " to " + max + " characters");
			return false;
		}
		return true;
	}

	private boolean checkTags(ConstraintValidatorContext context, List<String> tags) {
		if (tags == null) {
			add(context, "tags", "tags cannot be null");
			return false;
		}
		if (tags.size() > 10) {
			add(context, "tags", "tags can have at most 10 tags");
			return false;
		}
		for (String tag : tags) {
			if (tag == null || tag.isBlank() || tag.trim().length() > 40) {
				add(context, "tags", "each tag must be 1 to 40 characters");
				return false;
			}
		}
		return true;
	}

	private void add(ConstraintValidatorContext context, String field, String message) {
		context.buildConstraintViolationWithTemplate(message).addPropertyNode(field).addConstraintViolation();
	}
}
