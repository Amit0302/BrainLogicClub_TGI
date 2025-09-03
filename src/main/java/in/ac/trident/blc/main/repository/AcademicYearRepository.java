package in.ac.trident.blc.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ac.trident.blc.main.model.AcademicYear;

public interface AcademicYearRepository extends JpaRepository<AcademicYear, Integer> {
	List<AcademicYear> findByIsActiveTrueOrderByYearDesc();

	List<AcademicYear> findByOrderByYearDesc();

	List<AcademicYear> findAllByOrderByIdDesc();
}
