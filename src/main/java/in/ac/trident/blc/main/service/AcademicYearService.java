package in.ac.trident.blc.main.service;

import java.util.List;

import org.springframework.data.domain.Page;

import in.ac.trident.blc.main.model.AcademicYear;

public interface AcademicYearService {
	List<AcademicYear> getAllAcademicYears();

	Page<AcademicYear> getAllAcademicYearsPaginated(int page, int size);

	List<AcademicYear> getActiveAcademicYears();

	AcademicYear saveAcademicYear(AcademicYear academicYear);

	AcademicYear getAcademicYearById(Integer id);

	void changeStatus(Integer id);
}
