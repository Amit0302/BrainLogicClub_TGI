package in.ac.trident.blc.main.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import in.ac.trident.blc.main.model.Team;
import in.ac.trident.blc.main.repository.TeamRepository;

@Service
public class TeamServiceImpl implements TeamService {
	@Autowired
	private TeamRepository teamRepository;
	@Value("${file.upload-dir}")
	private String uploadDir;

	@Override
	public Boolean saveTeam(Team team, MultipartFile image) {
		if (team == null || image == null || image.isEmpty()) {
			return false;
		}

		try {

			String fileName = StringUtils.cleanPath(image.getOriginalFilename());
			team.setImage(fileName);

			Path teamUploadPath = Paths.get(uploadDir, "team");

			if (!Files.exists(teamUploadPath)) {
				Files.createDirectories(teamUploadPath);
			}

			Path savePath = teamUploadPath.resolve(fileName);
			Files.copy(image.getInputStream(), savePath, StandardCopyOption.REPLACE_EXISTING);

			teamRepository.save(team);
			return true;

		} catch (IOException e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public List<Team> getAllTeam() {

		return teamRepository.findAllByOrderByIdAsc();
	}

	@Override
	public void deleteTeam(Integer id) {
		teamRepository.deleteById(id);
	}

	@Override
	public Team getTeamDetailsById(Integer id) {

		return teamRepository.findById(id).get();
	}

	@Override
	public Boolean updateTeam(Team updatedTeam, MultipartFile image) {
		try {
			Team existingTeam = teamRepository.findById(updatedTeam.getId()).get();
			if (existingTeam == null) {
				return false;
			}
			existingTeam.setName(updatedTeam.getName());
			existingTeam.setAcademicInfo(updatedTeam.getAcademicInfo());
			existingTeam.setRole(updatedTeam.getRole());
			existingTeam.setLinkedin(updatedTeam.getLinkedin());
			existingTeam.setInstagram(updatedTeam.getInstagram());
			existingTeam.setFacebook(updatedTeam.getFacebook());
			existingTeam.setTwitter(updatedTeam.getTwitter());
			existingTeam.setWatsapp(updatedTeam.getWatsapp());

			if (image != null && !image.isEmpty()) {
				String fileName = image.getOriginalFilename();
				existingTeam.setImage(fileName);

				Path teamUploadPath = Paths.get(uploadDir, "team");

				if (!Files.exists(teamUploadPath)) {
					Files.createDirectories(teamUploadPath);
				}

				Path savePath = teamUploadPath.resolve(fileName);
				Files.copy(image.getInputStream(), savePath, StandardCopyOption.REPLACE_EXISTING);
			}

			teamRepository.save(existingTeam);
			return true;

		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

}
