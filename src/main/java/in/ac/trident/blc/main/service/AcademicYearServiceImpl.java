package in.ac.trident.blc.main.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import in.ac.trident.blc.main.model.AcademicYear;
import in.ac.trident.blc.main.repository.AcademicYearRepository;

@Service
public class AcademicYearServiceImpl implements AcademicYearService {

	@Autowired
	private AcademicYearRepository academicYearRepository;

	@Override
	public List<AcademicYear> getAllAcademicYears() {
		return academicYearRepository.findAllByOrderByIdDesc();
	}

	@Override
	public Page<AcademicYear> getAllAcademicYearsPaginated(int page, int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
		return academicYearRepository.findAll(pageable);
	}

	@Override
	public List<AcademicYear> getActiveAcademicYears() {
		return academicYearRepository.findByIsActiveTrueOrderByYearDesc();
	}

	@Override
	public AcademicYear saveAcademicYear(AcademicYear academicYear) {
		return academicYearRepository.save(academicYear);
	}

	@Override
	public AcademicYear getAcademicYearById(Integer id) {
		Optional<AcademicYear> optional = academicYearRepository.findById(id);
		return optional.orElse(null);
	}

	@Override
	public void changeStatus(Integer id) {
		AcademicYear academicYear = getAcademicYearById(id);
		if (academicYear != null) {
			if (academicYear.getIsActive()) {
				academicYear.setIsActive(false);
				academicYearRepository.save(academicYear);

			} else {
				academicYear.setIsActive(true);
				academicYearRepository.save(academicYear);
			}
		}

	}

}
