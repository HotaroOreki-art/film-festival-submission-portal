package edu.sst.filmfestivalsubmissionportal.dto;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = FilmEntryPatchRequestValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidFilmEntryPatch {

	String message() default "Invalid listing patch";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}
