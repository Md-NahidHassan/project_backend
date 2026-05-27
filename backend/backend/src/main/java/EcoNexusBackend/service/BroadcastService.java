package EcoNexusBackend.service;

import EcoNexusBackend.model.BroadcastHistory;
import EcoNexusBackend.repository.BroadcastHistoryRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDateTime;

@Service
public class BroadcastService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private BroadcastHistoryRepository broadcastHistoryRepository;

    public void processAndSendBroadcast(MultipartFile file, String messageBody) throws Exception {
        int totalRecipients = 0;
        int successfulDeliveries = 0;

        try (BufferedReader fileReader = new BufferedReader(new InputStreamReader(file.getInputStream(), "UTF-8"));
             CSVParser csvParser = new CSVParser(fileReader,
                     CSVFormat.DEFAULT.withFirstRecordAsHeader().withIgnoreHeaderCase().withTrim())) {

            Iterable<CSVRecord> csvRecords = csvParser.getRecords();

            for (CSVRecord csvRecord : csvRecords) {
                String email = null;

                if (csvRecord.isMapped("email")) {
                    email = csvRecord.get("email");
                } else if (csvRecord.size() >= 1) {
                    email = csvRecord.get(0);
                }

                if (email != null && email.contains("@")) {
                    totalRecipients++;
                    try {
                        sendEmail(email.trim(), "EcoNexus Campaign Update", messageBody);
                        successfulDeliveries++;
                    } catch (Exception e) {
                        System.err.println("Error sending to " + email);
                    }
                }
            }

            // হিস্ট্রি সেভ করা
            BroadcastHistory history = new BroadcastHistory();
            history.setMessage(messageBody);
            history.setTotalRecipients(totalRecipients);
            history.setSuccessfulDeliveries(successfulDeliveries);
            history.setBroadcastTime(LocalDateTime.now());
            broadcastHistoryRepository.save(history);
        }
    }

    private void sendEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }
}