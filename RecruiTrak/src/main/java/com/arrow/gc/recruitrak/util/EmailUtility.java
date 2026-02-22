
package com.arrow.gc.recruitrak.util;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.arrow.gc.recruitrak.service.EmailTemplateService;

import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

@Component

public class EmailUtility {

	// Inject SMTP configuration values from application.properties
	@Autowired

	private EmailTemplateService emailTemplateService;

	@Value("${spring.mail.host}")
	private String mailHost;

//    @Value("${spring.mail.port}")
//    private int mailPort;
//
//    @Value("${spring.mail.username}")
//    private String mailUsername;
//
//    @Value("${spring.mail.password}")
//    private String mailPassword;
//
//    @Value("${spring.mail.properties.mail.smtp.auth}")
//    private boolean mailSmtpAuth;
//
//    @Value("${spring.mail.properties.mail.smtp.starttls.enable}")
//    private boolean mailStartTlsEnable;
//
//    @Value("${spring.mail.properties.mail.smtp.connectiontimeout}")
//    private int connectionTimeout;
//
//    @Value("${spring.mail.properties.mail.smtp.timeout}")
//    private int timeout;
//
//    @Value("${spring.mail.properties.mail.smtp.writetimeout}")
//    private int writeTimeout;

	public boolean sendHtmlEmail(String senderEmail, List<String> recipientEmails, String subject, Long requestId,
			String jobRole, String eventDescription, LocalDateTime startDateTime, LocalDateTime endDateTime) {

		try {
			// SMTP properties

			Properties properties = new Properties();
			properties.put("mail.smtp.host", mailHost);
//        properties.put("mail.smtp.port", "25"); // Adjust port if needed

			// Create session

			Session session = Session.getInstance(properties);

			// Create message

			MimeMessage message = new MimeMessage(session);
			message.setFrom(new InternetAddress(senderEmail));

			// Add recipients

			for (String recipientEmail : recipientEmails) {
				message.addRecipient(Message.RecipientType.TO, new InternetAddress(recipientEmail));
			}

			message.setSubject(subject);

			// Create the calendar event in iCalendar format

			ZonedDateTime startUtc = startDateTime.atZone(ZoneId.systemDefault()).withZoneSameInstant(ZoneId.of("UTC"));
			ZonedDateTime endUtc = endDateTime.atZone(ZoneId.systemDefault()).withZoneSameInstant(ZoneId.of("UTC"));

			// Log the converted times

//	        logger.info("Start UTC: {}, End UTC: {}", startUtc, endUtc);

			// Create the calendar event in iCalendar format

			StringBuilder icsContent = new StringBuilder();
			icsContent.append("BEGIN:VCALENDAR\r").append("VERSION:2.0\r")
					.append("PRODID:-//Arrow Electronics//RecruiTrak Scheduler//EN\r").append("CALSCALE:GREGORIAN\r")
					.append("METHOD:REQUEST\r").append("BEGIN:VEVENT\r").append("UID:")
					.append(UUID.randomUUID().toString()).append("\r").append("DTSTAMP:")
					.append(formatToICSDateTime(LocalDateTime.now())).append("\r").append("DTSTART;TZID=Asia/Kolkata:")
					.append(formatToICSDateTimeWithTimeZone(startUtc)).append("\r").append("DTEND;TZID=Asia/Kolkata:")
					.append(formatToICSDateTimeWithTimeZone(endUtc)).append("\r").append("SUMMARY:").append(subject)
					.append("\r").append("DESCRIPTION:").append(eventDescription).append("\r")
					.append("STATUS:CONFIRMED\r").append("SEQUENCE:0\r").append("BEGIN:VALARM\r")
					.append("TRIGGER:-PT15M\r").append("ACTION:DISPLAY\r").append("DESCRIPTION:Reminder\r")
					.append("END:VALARM\r").append("END:VEVENT\r").append("END:VCALENDAR\r");

			// Fetch the email template from the database

			Map<String, String> placeholders = Map.of("requestId", String.valueOf(requestId), "jobRole", jobRole,
					"eventDescription", eventDescription

			);

			String htmlBody = emailTemplateService.getProcessedTemplate("Interview Schedule Notification",
					placeholders);

			// SMTP properties and email sending logic (same as before)
			MimeBodyPart htmlPart = new MimeBodyPart();

//				String templatePath = "src/main/resources/templates/email-template.html";
			
//				Map<String, String> placeholders = new HashMap();
//				placeholders.put("requestId", String.valueOf(requestId));
//				placeholders.put("jobRole", jobRole);
//				placeholders.put("eventDescription", eventDescription);
			//
//				String htmlBody = loadHtmlTemplate(templatePath, placeholders);

			htmlPart.setContent(htmlBody, "text/html");

			// Create the calendar attachment

			MimeBodyPart calendarPart = new MimeBodyPart();
			calendarPart.setContent(icsContent.toString(), "text/calendar; charset=UTF-8; method=REQUEST");
			calendarPart.setHeader("Content-Type", "text/calendar; charset=UTF-8; method=REQUEST");
			calendarPart.setHeader("Content-Disposition", "inline; filename=\"invite.ics\"");
			calendarPart.setHeader("Content-Class", "urn:content-classes:calendarmessage");

			// Combine the parts into a multipart message

			MimeMultipart multipart = new MimeMultipart();
			multipart.addBodyPart(htmlPart);
			multipart.addBodyPart(calendarPart);

			message.setContent(multipart);

			// Add additional headers for Outlook

			message.addHeader("X-MS-OLK-FORCEINSPECTOROPEN", "TRUE");
			message.addHeader("Content-Class", "urn:content-classes:calendarmessage");

			// Send email

			Transport.send(message);
			return true;

		} catch (Exception e) {
			System.err.println("Error sending email: " + e.getMessage());
			e.printStackTrace();
			return false;
		}
	}

	private String formatToICSDateTime(LocalDateTime dateTime) {
		return dateTime.atZone(ZoneId.systemDefault()).withZoneSameInstant(ZoneId.of("UTC"))
				.format(DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'"));
	}

	private String formatToICSDateTimeWithTimeZone(ZonedDateTime dateTime) {
		return dateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss"));
	}

	private String loadHtmlTemplate(String templatePath, Map<String, String> placeholders) {
		try {
			// Read the HTML template file

			String htmlContent = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(templatePath)));

			// Replace placeholders with actual values

			for (Map.Entry<String, String> entry : placeholders.entrySet()) {
				String placeholder = entry.getKey(); // e.g., "requestId"
				String value = entry.getValue(); // e.g., "12345"
				htmlContent = htmlContent.replace("{{" + placeholder + "}}", value);
			}

			return htmlContent;
		} catch (Exception e) {
			System.err.println("Error loading HTML template: " + e.getMessage());
			e.printStackTrace();
			return "";
		}
	}

}
