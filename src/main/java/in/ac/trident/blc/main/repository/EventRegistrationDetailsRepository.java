package in.ac.trident.blc.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ac.trident.blc.main.model.Event;
import in.ac.trident.blc.main.model.EventRegistrationDetails;
import in.ac.trident.blc.main.model.UserDetails;

public interface EventRegistrationDetailsRepository extends JpaRepository<EventRegistrationDetails, Integer> {

	boolean existsByEventAndRegisteredUser(Event event, UserDetails registeredUser);

	void deleteByEventAndRegisteredUser(Event event, UserDetails registeredUser);

	List<EventRegistrationDetails> findByRegisteredUser(UserDetails user);

	List<EventRegistrationDetails> findByEventId(Integer eventId);

	List<EventRegistrationDetails> findByEventIdAndAttendanceTrue(Integer eventId);

}
