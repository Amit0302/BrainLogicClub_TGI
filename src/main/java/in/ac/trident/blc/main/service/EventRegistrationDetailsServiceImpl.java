package in.ac.trident.blc.main.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.ac.trident.blc.main.model.Event;
import in.ac.trident.blc.main.model.EventRegistrationDetails;
import in.ac.trident.blc.main.model.UserDetails;
import in.ac.trident.blc.main.repository.EventRegistrationDetailsRepository;

@Service
public class EventRegistrationDetailsServiceImpl implements EventRegistrationDetailsService {

	@Autowired
	private EventRegistrationDetailsRepository eventRegistrationDetailsRepository;

	@Override
	public boolean existsByEventAndUser(Event event, UserDetails user) {
		return eventRegistrationDetailsRepository.existsByEventAndRegisteredUser(event, user);
	}

	@Override
	public void save(EventRegistrationDetails registration) {
		eventRegistrationDetailsRepository.save(registration);
	}

	@Transactional
	@Override
	public void deleteByEventAndUser(Event event, UserDetails user) {
		eventRegistrationDetailsRepository.deleteByEventAndRegisteredUser(event, user);
	}

	@Override
	public List<EventRegistrationDetails> getByUser(UserDetails user) {
		return eventRegistrationDetailsRepository.findByRegisteredUser(user);
	}

	@Override
	public List<EventRegistrationDetails> getRegistrationsByEvent(Integer id) {

		return eventRegistrationDetailsRepository.findByEventId(id);
	}

	@Override
	public void updateAttendance(Integer registrationId, boolean status) {
		Optional<EventRegistrationDetails> optionalReg = eventRegistrationDetailsRepository.findById(registrationId);
		if (optionalReg.isPresent()) {
			EventRegistrationDetails reg = optionalReg.get();
			reg.setAttendance(status);
			eventRegistrationDetailsRepository.save(reg);
		} else {
			throw new RuntimeException("Registration not found with ID: " + registrationId);
		}
	}
}
