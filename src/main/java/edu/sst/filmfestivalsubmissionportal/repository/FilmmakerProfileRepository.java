package edu.sst.filmfestivalsubmissionportal.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;

public interface FilmmakerProfileRepository extends JpaRepository<FilmmakerProfile, Long> {

	Optional<FilmmakerProfile> findByEmailIgnoreCase(String email);

	@Query(
			value = "select distinct p from FilmmakerProfile p join p.genreTags tag where lower(tag) = lower(:tag)",
			countQuery = "select count(distinct p) from FilmmakerProfile p join p.genreTags tag where lower(tag) = lower(:tag)")
	Page<FilmmakerProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
