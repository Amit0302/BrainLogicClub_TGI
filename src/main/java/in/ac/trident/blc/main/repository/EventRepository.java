package in.ac.trident.blc.main.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import in.ac.trident.blc.main.model.Event;

public interface EventRepository extends JpaRepository<Event, Integer> {
	List<Event> findAllByOrderByIdDesc();

	Page<Event> findAllByOrderByIdDesc(Pageable pageable);

	Page<Event> findByTitleContainingIgnoreCase(String title, Pageable pageable);

}
