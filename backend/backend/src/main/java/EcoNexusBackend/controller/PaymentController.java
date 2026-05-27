package EcoNexusBackend.controller;

import EcoNexusBackend.model.Campaign;
import EcoNexusBackend.model.Transaction;
import EcoNexusBackend.repository.CampaignRepository;
import EcoNexusBackend.repository.TransactionRepository;
import EcoNexusBackend.service.PaymentService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Collections;

@RestController
@RequestMapping("/api/payments")
//
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class PaymentController {

    @Autowired private PaymentService paymentService;
    @Autowired private TransactionRepository transactionRepository;
    @Autowired private CampaignRepository campaignRepository;

    @PostMapping("/init")
    public ResponseEntity<?> startPayment(@RequestParam Long campaignId, @RequestParam Double amount) {
        String tranId = "TXN_" + System.currentTimeMillis();

        Transaction txn = new Transaction();
        txn.setTranId(tranId);
        txn.setAmount(amount);
        txn.setCampaignId(campaignId);
        txn.setStatus("PENDING");
        transactionRepository.save(txn);

        Campaign campaign = campaignRepository.findById(campaignId).orElse(null);
        String title = (campaign != null) ? campaign.getTitle() : "General Donation";

        String url = paymentService.initPayment(tranId, amount, title);
        return ResponseEntity.ok(Collections.singletonMap("url", url));
    }


    @RequestMapping(value = "/success/{tranId}", method = {RequestMethod.GET, RequestMethod.POST})
    public void paymentSuccess(@PathVariable String tranId, HttpServletResponse response) throws IOException {
        Transaction txn = transactionRepository.findById(tranId).orElse(null);

        if (txn != null && "PENDING".equals(txn.getStatus())) {
            txn.setStatus("SUCCESS");
            transactionRepository.save(txn);

            Campaign campaign = campaignRepository.findById(txn.getCampaignId()).orElse(null);
            if (campaign != null) {
                Double currentCollected = (campaign.getCollected() != null) ? campaign.getCollected() : 0.0;
                campaign.setCollected(currentCollected + txn.getAmount());

                Integer currentDonors = (campaign.getDonors() != null) ? campaign.getDonors() : 0;
                campaign.setDonors(currentDonors + 1);

                campaignRepository.save(campaign);
            }
        }

        response.sendRedirect("http://localhost:3000/dashboard?payment=success");
    }

    @RequestMapping(value = "/fail/{tranId}", method = {RequestMethod.GET, RequestMethod.POST})
    public void paymentFail(@PathVariable String tranId, HttpServletResponse response) throws IOException {
        Transaction txn = transactionRepository.findById(tranId).orElse(null);
        if (txn != null) {
            txn.setStatus("FAILED");
            transactionRepository.save(txn);
        }
        response.sendRedirect("http://localhost:3000/dashboard?payment=fail");
    }
}