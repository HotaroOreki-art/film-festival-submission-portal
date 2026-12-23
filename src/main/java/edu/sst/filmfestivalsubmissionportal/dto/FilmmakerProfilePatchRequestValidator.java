package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;
import java.util.regex.Pattern;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class FilmmakerProfilePatchRequestValidator
		implements ConstraintValidator<ValidFilmmakerProfilePatch, FilmmakerProfilePatchRequest> {

	private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

	@Override
	public boolean isValid(FilmmakerProfilePatchRequest request, ConstraintValidatorContext context) {
		if (request == null) {
			return true;
		}
		context.disableDefaultConstraintViolation();
		boolean valid = true;
		if (request.isNameSpecified()) {
			valid &= checkText(context, "name", request.getName(), 2, 100);
		}
		if (request.isEmailSpecified()) {
			valid &= checkEmail(context, request.getEmail());
		}
		if (request.isBioSpecified()) {
			valid &= checkText(context, "bio", request.getBio(), 5, 1000);
		}
		if (request.isGenreTagsSpecified()) {
			valid &= checkTags(context, "genreTags", request.getGenreTags());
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

	private boolean checkEmail(ConstraintValidatorContext context, String email) {
		if (email == null || email.isBlank()) {
			add(context, "email", "email is required");
			return false;
		}
		String trimmed = email.trim();
		if (trimmed.length() > 254 || !EMAIL.matcher(trimmed).matches()) {
			add(context, "email", "email must be a valid address of at most 254 characters");
			return false;
		}
		return true;
	}

	private boolean checkTags(ConstraintValidatorContext context, String field, List<String> tags) {
		if (tags == null) {
			add(context, field, field + " cannot be null");
			return false;
		}
		if (tags.size() > 10) {
			add(context, field, field + " can have at most 10 tags");
			return false;
		}
		for (String tag : tags) {
			if (tag == null || tag.isBlank() || tag.trim().length() > 40) {
				add(context, field, "each tag must be 1 to 40 characters");
				return false;
			}
		}
		return true;
	}

	private void add(ConstraintValidatorContext context, String field, String message) {
		context.buildConstraintViolationWithTemplate(message).addPropertyNode(field).addConstraintViolation();
	}
}
