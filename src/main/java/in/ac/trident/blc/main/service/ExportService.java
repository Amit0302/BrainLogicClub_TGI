package in.ac.trident.blc.main.service;

import java.util.List;

import in.ac.trident.blc.main.model.Event;
import in.ac.trident.blc.main.model.EventRegistrationDetails;
import in.ac.trident.blc.main.model.UserDetails;
import jakarta.servlet.http.HttpServletResponse;

public interface ExportService {
	void exportToPdf(List<UserDetails> users, List<String> fields, HttpServletResponse response);

	void exportToExcel(List<UserDetails> users, List<String> fields, HttpServletResponse response);

	void exportAllEventsToPdf(HttpServletResponse response);

	void exportAllEventsToExcel(HttpServletResponse response);

	void exportEventRegistrationsToPdf(Event event, List<EventRegistrationDetails> registrations,
			HttpServletResponse response);

	void exportEventRegistrationsToExcel(Event event, List<EventRegistrationDetails> registrations,
			HttpServletResponse response);

}