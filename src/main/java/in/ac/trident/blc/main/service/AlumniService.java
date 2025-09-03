package in.ac.trident.blc.main.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import in.ac.trident.blc.main.model.Alumni;

public interface AlumniService {
	List<Alumni> getAllAlumniDesc();

	public Page<Alumni> getPaginatedAlumni(int page, int size);

	boolean saveAlumni(Alumni alumni, MultipartFile image);

	void deleteAlumni(Integer id);

	Alumni getAlumniById(Integer id);

	boolean updateAlumni(Alumni alumni, MultipartFile image);
}
