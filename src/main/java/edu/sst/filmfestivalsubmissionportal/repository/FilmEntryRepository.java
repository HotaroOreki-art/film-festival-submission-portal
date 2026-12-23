package edu.sst.filmfestivalsubmissionportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;

public interface FilmEntryRepository extends JpaRepository<FilmEntry, Long> {

	@Query("select distinct e from FilmEntry e join e.tags tag where lower(tag) = lower(:tag)")
	List<FilmEntry> findDistinctByTag(@Param("tag") String tag);

	List<FilmEntry> findByOwner_Id(Long ownerId);
}
