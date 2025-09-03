package in.ac.trident.blc.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ac.trident.blc.main.model.Team;

public interface TeamRepository extends JpaRepository<Team, Integer> {
	List<Team> findAllByOrderByIdAsc();

}