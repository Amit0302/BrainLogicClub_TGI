package in.ac.trident.blc.main.service;

import java.util.List;

import in.ac.trident.blc.main.model.Event;
import in.ac.trident.blc.main.model.EventRegistrationDetails;
import in.ac.trident.blc.main.model.UserDetails;

public interface EventRegistrationDetailsService {
	boolean existsByEventAndUser(Event event, UserDetails user);

	void save(EventRegistrationDetails details);

	void deleteByEventAndUser(Event event, UserDetails user);

	List<EventRegistrationDetails> getByUser(UserDetails user);

	List<EventRegistrationDetails> getRegistrationsByEvent(Integer id);

	void updateAttendance(Integer registrationId, boolean status);

}
