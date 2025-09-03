package in.ac.trident.blc.main.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import in.ac.trident.blc.main.model.PhotoGallery;

public interface PhotoGalleryService {
	public List<PhotoGallery> getAllGalleryImages();

	public Page<PhotoGallery> getPaginatedGalleryImages(int page, int size);

	boolean uploadGalleryImages(MultipartFile[] images);

	void deleteImageById(Integer id);

}
