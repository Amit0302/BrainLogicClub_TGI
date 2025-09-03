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

import in.ac.trident.blc.main.model.Event;
import in.ac.trident.blc.main.model.EventImage;
import in.ac.trident.blc.main.model.EventRegistrationDetails;
import in.ac.trident.blc.main.repository.EventImageRepository;
import in.ac.trident.blc.main.repository.EventRegistrationDetailsRepository;
import in.ac.trident.blc.main.repository.EventRepository;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class EventServiceImpl implements EventService {
	@Autowired
	private EventRepository eventRepository;
	@Autowired
	private EventImageRepository eventImageRepository;
	@Autowired
	private EventRegistrationDetailsRepository eventRegistrationDetailsRepository;
	@Autowired
	private ExportService exportService;

	@Value("${file.upload-dir}")
	private String uploadDir;

	@Override
	public List<Event> getAllEvents() {

		return eventRepository.findAll();
	}

	@Override
	public Page<Event> getPaginatedEvents(int page, int size) {
		Pageable pageable = PageRequest.of(page, size);
		return eventRepository.findAllByOrderByIdDesc(pageable);
	}

	@Override
	public Page<Event> searchEventsByTitle(String det, int page, int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
		return eventRepository.findByTitleContainingIgnoreCase(det, pageable);
	}

	@Override
	public Event saveEvent(Event event, MultipartFile headImage, MultipartFile[] eventImages) {

		try {

			if (headImage != null && !headImage.isEmpty()) {
				String headImageName = headImage.getOriginalFilename();
				event.setHeadImage(headImageName);

				Path headImageUploadPath = Paths.get(uploadDir, "event_head");

				if (!Files.exists(headImageUploadPath)) {
					Files.createDirectories(headImageUploadPath);
				}

				Path headPath = headImageUploadPath.resolve(headImageName);
				Files.copy(headImage.getInputStream(), headPath, StandardCopyOption.REPLACE_EXISTING);

			} else {
				event.setHeadImage("default.jpg");
			}
			event.setStatus(true);

			Event savedEvent = eventRepository.save(event);

			if (eventImages != null && eventImages.length > 0) {

				Path galleryUploadPath = Paths.get(uploadDir, "event_gallery");
				if (!Files.exists(galleryUploadPath)) {
					Files.createDirectories(galleryUploadPath);
				}

				for (MultipartFile image : eventImages) {
					if (!image.isEmpty()) {
						String imageName = image.getOriginalFilename();
						Path imagePath = galleryUploadPath.resolve(imageName);
						Files.copy(image.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);

						EventImage eventImage = new EventImage();
						eventImage.setEvent(savedEvent);
						eventImage.setImageName(imageName);
						eventImageRepository.save(eventImage);
					}
				}
			}

			return savedEvent;

		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}

	}

	@Override
	public Boolean deleteEvent(Integer id) {
		Event event = eventRepository.findById(id).get();
		if (event != null) {
			eventRepository.delete(event);
			return true;
		}
		return false;
	}

	@Override
	public Event getEventById(Integer id) {

		return eventRepository.findById(id).orElse(null);
	}

	@Override
	public Boolean updateEvent(Event updatedEvent, MultipartFile headImage, MultipartFile[] eventImages) {
		try {
			Event existingEvent = eventRepository.findById(updatedEvent.getId()).orElse(null);
			if (existingEvent == null)
				return false;

			existingEvent.setTitle(updatedEvent.getTitle());
			existingEvent.setSmallDescription(updatedEvent.getSmallDescription());
			existingEvent.setLargeDescription(updatedEvent.getLargeDescription());
			existingEvent.setEventDate(updatedEvent.getEventDate());
			existingEvent.setEventTime(updatedEvent.getEventTime());
			existingEvent.setEventVenue(updatedEvent.getEventVenue());
			existingEvent.setStatus(updatedEvent.getStatus());

			if (headImage != null && !headImage.isEmpty()) {
				String headImageName = headImage.getOriginalFilename();
				existingEvent.setHeadImage(headImageName);

				Path headImageUploadPath = Paths.get(uploadDir, "event_head");
				if (!Files.exists(headImageUploadPath)) {
					Files.createDirectories(headImageUploadPath);
				}

				Path headPath = headImageUploadPath.resolve(headImageName);
				Files.copy(headImage.getInputStream(), headPath, StandardCopyOption.REPLACE_EXISTING);
			}

			if (eventImages != null && eventImages.length > 0) {
				Path galleryUploadPath = Paths.get(uploadDir, "event_gallery");
				if (!Files.exists(galleryUploadPath)) {
					Files.createDirectories(galleryUploadPath);
				}

				for (MultipartFile image : eventImages) {
					if (!image.isEmpty()) {
						String imageName = image.getOriginalFilename();

						Path imagePath = galleryUploadPath.resolve(imageName);
						Files.copy(image.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);

						EventImage eventImage = new EventImage();
						eventImage.setEvent(existingEvent);
						eventImage.setImageName(imageName);
						eventImageRepository.save(eventImage);
					}
				}
			}

			eventRepository.save(existingEvent);
			return true;

		} catch (IOException e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public List<Event> getAllLatestEvents() {

		return eventRepository.findAllByOrderByIdDesc();
	}

	@Override
	public void downloadEventRegistrationsPdf(Integer eventId, HttpServletResponse response) {
		Event event = eventRepository.findById(eventId).orElseThrow();
		List<EventRegistrationDetails> registrations = eventRegistrationDetailsRepository.findByEventId(event.getId());
		exportService.exportEventRegistrationsToPdf(event, registrations, response);
	}

	@Override
	public void exportEventRegistrationsToExcelById(Integer eventId, HttpServletResponse response) {
		Event event = eventRepository.findById(eventId).orElseThrow();
		List<EventRegistrationDetails> registrations = eventRegistrationDetailsRepository.findByEventId(event.getId());
		exportService.exportEventRegistrationsToExcel(event, registrations, response);
	}

	@Override
	public void downloadEventRegistrationsPdfAtt(Integer eventId, HttpServletResponse response) {
		Event event = eventRepository.findById(eventId).orElseThrow();
		List<EventRegistrationDetails> registrations = eventRegistrationDetailsRepository
				.findByEventIdAndAttendanceTrue(event.getId());
		exportService.exportEventRegistrationsToPdf(event, registrations, response);
	}

	@Override
	public void exportEventRegistrationsToExcelByIdAtt(Integer eventId, HttpServletResponse response) {
		Event event = eventRepository.findById(eventId).orElseThrow();
		List<EventRegistrationDetails> registrations = eventRegistrationDetailsRepository
				.findByEventIdAndAttendanceTrue(event.getId());
		exportService.exportEventRegistrationsToExcel(event, registrations, response);
	}

}
