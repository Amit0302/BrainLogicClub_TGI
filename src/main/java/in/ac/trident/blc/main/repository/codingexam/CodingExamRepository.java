package in.ac.trident.blc.main.repository.codingexam;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import in.ac.trident.blc.main.model.codingexam.CodingExam;

public interface CodingExamRepository extends JpaRepository<CodingExam, Long> {

	@Query("SELECT e FROM CodingExam e ORDER BY CASE e.status WHEN 'Open' THEN 1 WHEN 'Closed' THEN 2 ELSE 3 END, e.createdDate DESC")
	Page<CodingExam> findAllWithCustomSort(Pageable pageable);
}
