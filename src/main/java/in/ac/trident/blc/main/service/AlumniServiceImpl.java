package in.ac.trident.blc.main.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import in.ac.trident.blc.main.model.Alumni;
import in.ac.trident.blc.main.repository.AlumniRepository;

@Service
public class AlumniServiceImpl implements AlumniService {
	@Autowired
	private AlumniRepository alumniRepository;
	@Value("${file.upload-dir}")
	private String uploadDir;

	@Override
	public List<Alumni> getAllAlumniDesc() {
		return alumniRepository.findAllByOrderByIdDesc();
	}

	@Override
	public Page<Alumni> getPaginatedAlumni(int page, int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
		return alumniRepository.findAllByOrderByIdDesc(pageable);
	}

	@Override
	public boolean saveAlumni(Alumni alumni, MultipartFile image) {
		if (alumni == null || image == null || image.isEmpty()) {
			return false;
		}
		try {

			String fileName = image.getOriginalFilename();
			alumni.setImage(fileName);

			Path alumniUploadPath = Paths.get(uploadDir, "alumni");

			if (!Files.exists(alumniUploadPath)) {
				Files.createDirectories(alumniUploadPath);
			}

			Path savePath = alumniUploadPath.resolve(fileName);
			Files.copy(image.getInputStream(), savePath, StandardCopyOption.REPLACE_EXISTING);

			alumniRepository.save(alumni);
			return true;

		} catch (IOException e) {
			e.printStackTrace();
			return false;
		}

	}

	@Override
	public void deleteAlumni(Integer id) {

		alumniRepository.deleteById(id);
	}

	@Override
	public Alumni getAlumniById(Integer id) {
		return alumniRepository.findById(id).get();
	}

	@Override
	public boolean updateAlumni(Alumni alumni, MultipartFile image) {
		if (alumni == null || alumni.getId() == null) {
			return false;
		}

		Optional<Alumni> optionalAlumni = alumniRepository.findById(alumni.getId());
		if (optionalAlumni.isEmpty()) {
			return false;
		}

		Alumni existing = optionalAlumni.get();

		existing.setName(alumni.getName());
		existing.setRole(alumni.getRole());
		existing.setCompany(alumni.getCompany());
		existing.setMessage(alumni.getMessage());

		if (image != null && !image.isEmpty()) {
			try {
				String fileName = image.getOriginalFilename();
				existing.setImage(fileName); // update the image name

				Path alumniUploadPath = Paths.get(uploadDir, "alumni");

				if (!Files.exists(alumniUploadPath)) {
					Files.createDirectories(alumniUploadPath);
				}

				Path savePath = alumniUploadPath.resolve(fileName);

				Files.copy(image.getInputStream(), savePath, StandardCopyOption.REPLACE_EXISTING);

			} catch (IOException e) {
				e.printStackTrace();
				return false;
			}
		}

		alumniRepository.save(existing);
		return true;
	}

}
