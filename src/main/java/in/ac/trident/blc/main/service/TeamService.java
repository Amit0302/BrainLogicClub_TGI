package in.ac.trident.blc.main.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import in.ac.trident.blc.main.model.Team;

public interface TeamService {
	Boolean saveTeam(Team team, MultipartFile image);

	Boolean updateTeam(Team team, MultipartFile image);

	List<Team> getAllTeam();

	void deleteTeam(Integer id);

	Team getTeamDetailsById(Integer id);
}
