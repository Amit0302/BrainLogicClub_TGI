package in.ac.trident.blc.main.service;

import java.io.IOException;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.draw.LineSeparator;

import in.ac.trident.blc.main.model.Event;
import in.ac.trident.blc.main.model.EventRegistrationDetails;
import in.ac.trident.blc.main.model.UserDetails;
import in.ac.trident.blc.main.repository.EventRepository;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class ExportServiceImpl implements ExportService {
	@Autowired
	private EventRepository eventRepository;

	@Value("${file.upload-dir}")
	private String uploadDir;

	@Override
	public void exportToExcel(List<UserDetails> users, List<String> fields, HttpServletResponse response) {
		try (XSSFWorkbook workbook = new XSSFWorkbook()) {
			Sheet sheet = workbook.createSheet("Users");

			CellStyle headerStyle = workbook.createCellStyle();
			org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
			headerFont.setBold(true);
			headerFont.setColor(IndexedColors.WHITE.getIndex());
			headerStyle.setFont(headerFont);
			headerStyle.setFillForegroundColor(IndexedColors.BLUE.getIndex());
			headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
			headerStyle.setAlignment(HorizontalAlignment.CENTER);

			XSSFCellStyle rowStyle1 = workbook.createCellStyle();
			rowStyle1.setFillForegroundColor(new XSSFColor(new java.awt.Color(252, 228, 214), null));
			rowStyle1.setFillPattern(FillPatternType.SOLID_FOREGROUND);

			XSSFCellStyle rowStyle2 = workbook.createCellStyle();

			Row header = sheet.createRow(0);
			for (int i = 0; i < fields.size(); i++) {
				String formattedHeader = Arrays.stream(fields.get(i).split("(?=[A-Z])"))
						.map(word -> word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase())
						.collect(Collectors.joining(" "));
				Cell cell = header.createCell(i);
				cell.setCellValue(formattedHeader);
				cell.setCellStyle(headerStyle);
			}

			for (int i = 0; i < users.size(); i++) {
				Row row = sheet.createRow(i + 1);
				UserDetails user = users.get(i);
				CellStyle currentStyle = (i % 2 == 0) ? rowStyle1 : rowStyle2;

				for (int j = 0; j < fields.size(); j++) {
					String value = getFieldValue(user, fields.get(j));
					Cell cell = row.createCell(j);
					cell.setCellValue(value);
					cell.setCellStyle(currentStyle);
				}
			}

			for (int i = 0; i < fields.size(); i++) {
				sheet.autoSizeColumn(i);
			}

			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setHeader("Content-Disposition", "attachment; filename=users.xlsx");
			workbook.write(response.getOutputStream());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private String getFieldValue(UserDetails user, String field) {
		switch (field) {
		case "name":
			return user.getName();
		case "email":
			return user.getEmail();
		case "collegeEmail":
			return user.getCollegeEmail();
		case "registrationNumber":
			return user.getRegistrationNumber();
		case "academicYear":
			return user.getAcademicYear();
		case "branchAndSection":
			return user.getBranchAndSection();
		case "currentYear":
			return user.getCurrentYear();
		case "contactNumber":
			return user.getContactNumber();
		case "whatsappNumber":
			return user.getWhatsappNumber();
		case "profileImage":
			return user.getProfileImage();
		case "bio":
			return user.getBio();
		default:
			return "";
		}
	}

	@Override
	public void exportToPdf(List<UserDetails> users, List<String> fields, HttpServletResponse response) {
		try {
			Document document = new Document(PageSize.A4.rotate());
			response.setContentType("application/pdf");
			response.setHeader("Content-Disposition", "attachment; filename=User_Report.pdf");

			PdfWriter.getInstance(document, response.getOutputStream());
			document.open();

			Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new BaseColor(44, 62, 80));
			Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);
			Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.DARK_GRAY);
			Font highlightFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new BaseColor(52, 152, 219));
			Font footerFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, BaseColor.GRAY);

			BaseColor headerBg = new BaseColor(30, 136, 229);
			BaseColor evenRow = new BaseColor(245, 245, 245);
			BaseColor oddRow = BaseColor.WHITE;
			BaseColor borderColor = new BaseColor(200, 200, 200);

			Paragraph title = new Paragraph("USER DETAILS REPORT", titleFont);
			title.setAlignment(Element.ALIGN_CENTER);
			title.setSpacingAfter(7);
			document.add(title);
			document.add(new Chunk(new LineSeparator(1.5f, 100, borderColor, Element.ALIGN_CENTER, -2)));

			Paragraph meta = new Paragraph();
			meta.add(new Chunk("Generated on: ", highlightFont));
			meta.add(new Chunk(new SimpleDateFormat("MMMM dd, yyyy").format(new Date()), bodyFont));
			meta.add(Chunk.NEWLINE);
			meta.add(new Chunk("Total records: ", highlightFont));
			meta.add(new Chunk(String.valueOf(users.size()), bodyFont));
			meta.setSpacingAfter(12);
			document.add(meta);

			PdfPTable table = new PdfPTable(fields.size());
			table.setWidthPercentage(100);
			float[] widths = new float[fields.size()];
			Arrays.fill(widths, 1f);
			table.setWidths(widths);

			for (String field : fields) {
				String formattedHeader = Arrays.stream(field.split("(?=[A-Z])"))
						.map(word -> word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase())
						.collect(Collectors.joining(" "));
				PdfPCell cell = new PdfPCell(new Phrase(formattedHeader, headerFont));
				cell.setBackgroundColor(headerBg);
				cell.setHorizontalAlignment(Element.ALIGN_CENTER);
				cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
				cell.setPadding(7);
				cell.setBorderColor(borderColor);
				table.addCell(cell);
			}

			boolean even = false;
			for (UserDetails user : users) {
				for (String field : fields) {
					PdfPCell cell;
					if (field.equals("profileImage")) {
						try {
							String imagePath = Paths.get(uploadDir, "profile_image", user.getProfileImage()).toString();
							Image img = Image.getInstance(imagePath);
							img.scaleAbsolute(36, 36);
							cell = new PdfPCell(img, false);
						} catch (Exception e) {
							cell = new PdfPCell(new Phrase("No Image", bodyFont));
						}
					} else {
						String value = getFieldValue(user, field);
						Font font = field.equals("email") ? highlightFont : bodyFont;
						cell = new PdfPCell(new Phrase(value, font));
					}
					cell.setBackgroundColor(even ? evenRow : oddRow);
					cell.setPadding(6);
					cell.setHorizontalAlignment(Element.ALIGN_CENTER);
					cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
					cell.setBorderColor(borderColor);
					table.addCell(cell);
				}
				even = !even;
			}

			document.add(table);

			Paragraph footer = new Paragraph();
			footer.setSpacingBefore(20);
			footer.setAlignment(Element.ALIGN_RIGHT);
			footer.add(new Chunk("Generated by Brain Logic Club | ", footerFont));
			footer.add(new Chunk("© " + new SimpleDateFormat("yyyy").format(new Date()), footerFont));
			document.add(footer);

			document.close();
		} catch (Exception e) {
			throw new RuntimeException("Failed to generate PDF: " + e.getMessage(), e);
		}
	}

	@Override
	public void exportAllEventsToPdf(HttpServletResponse response) {
		try {
			List<Event> events = eventRepository.findAll();

			Document document = new Document(PageSize.A4.rotate());
			response.setContentType("application/pdf");
			response.setHeader("Content-Disposition", "attachment; filename=Events_Report.pdf");

			PdfWriter.getInstance(document, response.getOutputStream());
			document.open();

			Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new BaseColor(44, 62, 80));
			Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);
			Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.DARK_GRAY);
			Font highlightFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new BaseColor(52, 152, 219));
			Font footerFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, BaseColor.GRAY);

			BaseColor headerBg = new BaseColor(30, 136, 229);
			BaseColor evenRow = new BaseColor(245, 245, 245);
			BaseColor oddRow = BaseColor.WHITE;
			BaseColor borderColor = new BaseColor(200, 200, 200);

			Paragraph title = new Paragraph("ALL EVENTS REPORT", titleFont);
			title.setAlignment(Element.ALIGN_CENTER);
			title.setSpacingAfter(7);
			document.add(title);
			document.add(new Chunk(new LineSeparator(1.5f, 100, borderColor, Element.ALIGN_CENTER, -2)));

			Paragraph meta = new Paragraph();
			meta.add(new Chunk("Generated on: ", highlightFont));
			meta.add(new Chunk(new SimpleDateFormat("MMMM dd, yyyy").format(new Date()), bodyFont));
			meta.add(Chunk.NEWLINE);
			meta.add(new Chunk("Total events: ", highlightFont));
			meta.add(new Chunk(String.valueOf(events.size()), bodyFont));
			meta.setSpacingAfter(12);
			document.add(meta);

			PdfPTable table = new PdfPTable(6);
			table.setWidthPercentage(100);
			table.setWidths(new float[] { 2.5f, 4f, 2f, 2f, 3f, 2.5f });

			String[] headers = { "Title", "Small Description", "Date", "Time", "Venue", "Image" };
			for (String header : headers) {
				PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
				cell.setBackgroundColor(headerBg);
				cell.setHorizontalAlignment(Element.ALIGN_CENTER);
				cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
				cell.setPadding(7);
				cell.setBorderColor(borderColor);
				table.addCell(cell);
			}

			boolean even = false;
			for (Event event : events) {

				table.addCell(makeCell(event.getTitle(), bodyFont, even, borderColor));
				table.addCell(makeCell(event.getSmallDescription(), bodyFont, even, borderColor));
				table.addCell(makeCell(event.getEventDate(), bodyFont, even, borderColor));
				table.addCell(makeCell(event.getEventTime(), bodyFont, even, borderColor));
				table.addCell(makeCell(event.getEventVenue(), bodyFont, even, borderColor));
				PdfPCell imageCell;
				try {

					String imagePath = Paths.get(uploadDir, "event_head", event.getHeadImage()).toString();
					Image img = Image.getInstance(imagePath);
					img.scaleAbsolute(40, 40);
					imageCell = new PdfPCell(img, false);
				} catch (Exception e) {
					imageCell = new PdfPCell(new Phrase("No Image", bodyFont));
				}
				imageCell.setHorizontalAlignment(Element.ALIGN_CENTER);
				imageCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
				imageCell.setPadding(5);
				imageCell.setBackgroundColor(even ? evenRow : oddRow);
				imageCell.setBorderColor(borderColor);
				table.addCell(imageCell);

				even = !even;
			}

			document.add(table);

			Paragraph footer = new Paragraph();
			footer.setSpacingBefore(20);
			footer.setAlignment(Element.ALIGN_RIGHT);
			footer.add(new Chunk("Generated by Brain Logic Club | ", footerFont));
			footer.add(new Chunk("© " + new SimpleDateFormat("yyyy").format(new Date()), footerFont));
			document.add(footer);

			document.close();
		} catch (Exception e) {
			throw new RuntimeException("Failed to generate Events PDF: " + e.getMessage(), e);
		}
	}

	private PdfPCell makeCell(String value, Font font, boolean even, BaseColor borderColor) {
		PdfPCell cell = new PdfPCell(new Phrase(value != null ? value : "", font));
		cell.setBackgroundColor(even ? new BaseColor(245, 245, 245) : BaseColor.WHITE);
		cell.setPadding(6);
		cell.setHorizontalAlignment(Element.ALIGN_CENTER);
		cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
		cell.setBorderColor(borderColor);
		return cell;
	}

	@Override
	public void exportAllEventsToExcel(HttpServletResponse response) {
		List<Event> events = eventRepository.findAll();

		try (XSSFWorkbook workbook = new XSSFWorkbook()) {
			Sheet sheet = workbook.createSheet("All Events");

			CellStyle headerStyle = workbook.createCellStyle();
			org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont(); // ✅ Fully qualified to avoid confusion
			headerFont.setBold(true);
			headerFont.setColor(IndexedColors.WHITE.getIndex());
			headerStyle.setFont(headerFont);
			headerStyle.setFillForegroundColor(IndexedColors.BLUE.getIndex());
			headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
			headerStyle.setAlignment(HorizontalAlignment.CENTER);

			XSSFCellStyle rowStyle1 = workbook.createCellStyle();
			rowStyle1.setFillForegroundColor(new XSSFColor(new java.awt.Color(252, 228, 214), null));
			rowStyle1.setFillPattern(FillPatternType.SOLID_FOREGROUND);

			XSSFCellStyle rowStyle2 = workbook.createCellStyle(); // default white

			String[] headers = { "Title", "Small Description", "Date", "Time", "Venue" };
			Row headerRow = sheet.createRow(0);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = headerRow.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);
			}

			for (int i = 0; i < events.size(); i++) {
				Event event = events.get(i);
				Row row = sheet.createRow(i + 1);
				CellStyle style = (i % 2 == 0) ? rowStyle1 : rowStyle2;

				String[] values = { event.getTitle(), event.getSmallDescription(), event.getEventDate(),
						event.getEventTime(), event.getEventVenue() };

				for (int j = 0; j < values.length; j++) {
					Cell cell = row.createCell(j);
					cell.setCellValue(values[j] != null ? values[j] : "");
					cell.setCellStyle(style);
				}
			}

			for (int i = 0; i < headers.length; i++) {
				sheet.autoSizeColumn(i);
			}

			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setHeader("Content-Disposition", "attachment; filename=all_events.xlsx");
			workbook.write(response.getOutputStream());

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	@Override
	public void exportEventRegistrationsToPdf(Event event, List<EventRegistrationDetails> registrations,
			HttpServletResponse response) {
		try {
			Document document = new Document(PageSize.A4.rotate());
			response.setContentType("application/pdf");
			response.setHeader("Content-Disposition",
					"attachment; filename=" + event.getTitle().replaceAll("\\s+", "_") + "_Registrations.pdf");

			PdfWriter.getInstance(document, response.getOutputStream());
			document.open();

			Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new BaseColor(44, 62, 80));
			Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.GRAY);
			Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);
			Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.DARK_GRAY);
			Font highlightFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new BaseColor(52, 152, 219));
			Font footerFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, BaseColor.GRAY);

			BaseColor headerBg = new BaseColor(30, 136, 229);
			BaseColor evenRow = new BaseColor(245, 245, 245);
			BaseColor oddRow = BaseColor.WHITE;
			BaseColor borderColor = new BaseColor(200, 200, 200);

			Paragraph title = new Paragraph("REGISTRATION DETAILS - " + event.getTitle(), titleFont);
			title.setAlignment(Element.ALIGN_CENTER);
			title.setSpacingAfter(7);
			document.add(title);
			document.add(new Chunk(new LineSeparator(1.5f, 100, borderColor, Element.ALIGN_CENTER, -2)));

			Paragraph meta = new Paragraph();
			meta.add(new Chunk("Date: ", highlightFont));
			meta.add(new Chunk(event.getEventDate(), bodyFont));
			meta.add(new Chunk("    Time: ", highlightFont));
			meta.add(new Chunk(event.getEventTime(), bodyFont));
			meta.add(new Chunk("    Venue: ", highlightFont));
			meta.add(new Chunk(event.getEventVenue(), bodyFont));
			meta.add(Chunk.NEWLINE);
			meta.add(new Chunk("Total Registrations: ", highlightFont));
			meta.add(new Chunk(String.valueOf(registrations.size()), bodyFont));
			meta.setSpacingAfter(12);
			document.add(meta);

			PdfPTable table = new PdfPTable(9);
			table.setWidthPercentage(100);
			table.setWidths(new float[] { 1.2f, 3f, 3f, 4f, 3f, 2f, 2f, 2.5f, 2.5f });

			String[] headers = { "Sl No", "Name", "Email", "College Email", "Registration Number", "Academic Year",
					"Registered Member", "Registration Date", "Branch & Section" };

			for (String header : headers) {
				PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
				cell.setBackgroundColor(headerBg);
				cell.setHorizontalAlignment(Element.ALIGN_CENTER);
				cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
				cell.setPadding(6);
				cell.setBorderColor(borderColor);
				table.addCell(cell);
			}

			boolean even = false;
			int slNo = 1;
			for (EventRegistrationDetails reg : registrations) {
				BaseColor bg = even ? evenRow : oddRow;
				table.addCell(makeCell(String.valueOf(slNo++), bodyFont, bg, borderColor));
				table.addCell(makeCell(reg.getName(), bodyFont, bg, borderColor));
				table.addCell(makeCell(reg.getEmail(), bodyFont, bg, borderColor));
				table.addCell(makeCell(reg.getCollegeEmail(), bodyFont, bg, borderColor));
				table.addCell(makeCell(reg.getRegistrationNumber(), bodyFont, bg, borderColor));
				table.addCell(makeCell(reg.getAcademicYear(), bodyFont, bg, borderColor));
				table.addCell(makeCell(reg.isRegisteredMember() ? "Yes" : "No", bodyFont, bg, borderColor));
				String formattedDate = reg.getRegistrationDate() != null
						? reg.getRegistrationDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy, hh:mm a"))
						: "";
				table.addCell(makeCell(formattedDate, bodyFont, bg, borderColor));

				table.addCell(makeCell(reg.getBranchAndSection(), bodyFont, bg, borderColor));
				even = !even;
			}

			document.add(table);

			Paragraph footer = new Paragraph();
			footer.setSpacingBefore(20);
			footer.setAlignment(Element.ALIGN_RIGHT);
			footer.add(new Chunk("Generated by Brain Logic Club | ", footerFont));
			footer.add(new Chunk("© " + new SimpleDateFormat("yyyy").format(new Date()), footerFont));
			document.add(footer);

			document.close();
		} catch (Exception e) {
			throw new RuntimeException("Failed to generate registration PDF: " + e.getMessage(), e);
		}
	}

	private PdfPCell makeCell(String text, Font font, BaseColor bgColor, BaseColor borderColor) {
		PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "", font));
		cell.setBackgroundColor(bgColor);
		cell.setBorderColor(borderColor);
		cell.setHorizontalAlignment(Element.ALIGN_CENTER);
		cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
		cell.setPadding(6);
		return cell;
	}

	@Override
	public void exportEventRegistrationsToExcel(Event event, List<EventRegistrationDetails> registrations,
			HttpServletResponse response) {
		try (XSSFWorkbook workbook = new XSSFWorkbook()) {
			Sheet sheet = workbook.createSheet("Event Registrations");

			CellStyle headerStyle = workbook.createCellStyle();
			org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
			headerFont.setBold(true);
			headerFont.setColor(IndexedColors.WHITE.getIndex());
			headerStyle.setFont(headerFont);
			headerStyle.setFillForegroundColor(IndexedColors.BLUE.getIndex());
			headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
			headerStyle.setAlignment(HorizontalAlignment.CENTER);

			XSSFCellStyle rowStyle1 = workbook.createCellStyle();
			rowStyle1.setFillForegroundColor(new XSSFColor(new java.awt.Color(252, 228, 214), null));
			rowStyle1.setFillPattern(FillPatternType.SOLID_FOREGROUND);

			XSSFCellStyle rowStyle2 = workbook.createCellStyle(); // default white

			String[] headers = { "Sl No", "Name", "Email", "College Email", "Registration Number", "Academic Year 1",
					"Academic Year 2", "Academic Year 3", "Registered Member", "Registration Date" };

			Row headerRow = sheet.createRow(0);
			for (int i = 0; i < headers.length; i++) {
				Cell cell = headerRow.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);
			}

			for (int i = 0; i < registrations.size(); i++) {
				EventRegistrationDetails r = registrations.get(i);
				Row row = sheet.createRow(i + 1);
				CellStyle style = (i % 2 == 0) ? rowStyle1 : rowStyle2;

				String[] values = { String.valueOf(i + 1), r.getName(), r.getEmail(), r.getCollegeEmail(),
						r.getRegistrationNumber(), r.getAcademicYear(), r.getAcademicYear(), r.getAcademicYear(),
						r.isRegisteredMember() ? "Yes" : "No",
						r.getRegistrationDate() != null
								? r.getRegistrationDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy, hh:mm a"))
								: "" };

				for (int j = 0; j < values.length; j++) {
					Cell cell = row.createCell(j);
					cell.setCellValue(values[j] != null ? values[j] : "");
					cell.setCellStyle(style);
				}
			}

			for (int i = 0; i < headers.length; i++) {
				sheet.autoSizeColumn(i);
			}

			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			String filename = event.getTitle().replaceAll("\\s+", "_") + "_registrations.xlsx";
			response.setHeader("Content-Disposition", "attachment; filename=" + filename);
			workbook.write(response.getOutputStream());

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

}
