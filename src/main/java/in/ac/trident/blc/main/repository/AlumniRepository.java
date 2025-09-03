package in.ac.trident.blc.main.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import in.ac.trident.blc.main.model.Alumni;

public interface AlumniRepository extends JpaRepository<Alumni, Integer> {
	List<Alumni> findAllByOrderByIdDesc();

	Page<Alumni> findAllByOrderByIdDesc(Pageable pageable);
}
