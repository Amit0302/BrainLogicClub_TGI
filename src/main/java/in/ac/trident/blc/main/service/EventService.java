package in.ac.trident.blc.main.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import in.ac.trident.blc.main.model.Event;
import jakarta.servlet.http.HttpServletResponse;

public interface EventService {
	List<Event> getAllEvents();

	Event saveEvent(Event event, MultipartFile headImage, MultipartFile[] eventImages);

	Boolean deleteEvent(Integer id);

	Event getEventById(Integer id);

	Boolean updateEvent(Event event, MultipartFile headImage, MultipartFile[] newEventImages);

	List<Event> getAllLatestEvents();

	Page<Event> getPaginatedEvents(int page, int size);

	Page<Event> searchEventsByTitle(String trim, int page, int size);

	void downloadEventRegistrationsPdf(Integer eventId, HttpServletResponse response);

	void exportEventRegistrationsToExcelById(Integer eventId, HttpServletResponse response);

	void downloadEventRegistrationsPdfAtt(Integer eventId, HttpServletResponse response);

	void exportEventRegistrationsToExcelByIdAtt(Integer eventId, HttpServletResponse response);

}
