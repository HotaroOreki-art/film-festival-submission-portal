package edu.sst.filmfestivalsubmissionportal.exception;

public class DuplicateFilmmakerProfileEmailException extends RuntimeException {

	public DuplicateFilmmakerProfileEmailException(String email) {
		super("Contact email " + email + " already belongs to another profile");
	}
}
