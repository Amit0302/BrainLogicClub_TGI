package in.ac.trident.blc.main.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import in.ac.trident.blc.main.model.PhotoGallery;
import in.ac.trident.blc.main.repository.PhotoGalleryRepository;

@Service
public class PhotoGalleryServiceImpl implements PhotoGalleryService {
	@Autowired
	private PhotoGalleryRepository photoGalleryRepository;

	@Value("${file.upload-dir}")
	private String uploadDir;

	@Override
	public List<PhotoGallery> getAllGalleryImages() {

		return photoGalleryRepository.findAllByOrderByIdDesc();
	}

	@Override
	public Page<PhotoGallery> getPaginatedGalleryImages(int page, int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
		return photoGalleryRepository.findAll(pageable);
	}

	@Override
	public boolean uploadGalleryImages(MultipartFile[] images) {
		boolean success = true;

		try {
			Path galleryUploadPath = Paths.get(uploadDir, "gallery");

			if (!Files.exists(galleryUploadPath)) {
				Files.createDirectories(galleryUploadPath);
			}

			for (MultipartFile image : images) {
				if (!image.isEmpty()) {
					String imageName = image.getOriginalFilename();

					Path savePath = galleryUploadPath.resolve(imageName);
					Files.copy(image.getInputStream(), savePath, StandardCopyOption.REPLACE_EXISTING);

					// Save to DB
					PhotoGallery photo = new PhotoGallery();
					photo.setImage(imageName);
					photoGalleryRepository.save(photo);
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
			success = false;
		}

		return success;
	}

	@Override
	public void deleteImageById(Integer id) {
		photoGalleryRepository.deleteById(id);
	}

}
