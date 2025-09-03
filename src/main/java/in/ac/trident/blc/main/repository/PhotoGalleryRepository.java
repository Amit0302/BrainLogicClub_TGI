package in.ac.trident.blc.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ac.trident.blc.main.model.PhotoGallery;

public interface PhotoGalleryRepository extends JpaRepository<PhotoGallery, Integer> {
	List<PhotoGallery> findAllByOrderByIdDesc();

}
