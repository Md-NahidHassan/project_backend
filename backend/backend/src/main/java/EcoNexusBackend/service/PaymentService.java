package EcoNexusBackend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class PaymentService {

    @Value("${sslcommerz.store.id}")
    private String storeId;

    @Value("${sslcommerz.store.password}")
    private String storePassword;

    public String initPayment(String tranId, Double amount, String campaignTitle) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();

            map.add("store_id", storeId);
            map.add("store_passwd", storePassword);


            map.add("total_amount", String.format("%.2f", amount));
            map.add("currency", "BDT");
            map.add("tran_id", tranId);

            // Redirect URLs
            map.add("success_url", "http://localhost:8080/api/payments/success/" + tranId);
            map.add("fail_url", "http://localhost:8080/api/payments/fail/" + tranId);
            map.add("cancel_url", "http://localhost:8080/api/payments/cancel/" + tranId);

            // Customer Info
            map.add("cus_name", "Nahid Hasan 231");
            map.add("cus_email", "nahid1332020@gmail.com");
            map.add("cus_phone", "01774395000");
            map.add("cus_add1", "Dhaka");
            map.add("cus_city", "Dhaka");
            map.add("cus_country", "Bangladesh");

            map.add("shipping_method", "NO");
            map.add("product_name", campaignTitle);
            map.add("product_category", "Donation");
            map.add("product_profile", "non-physical-goods");

            // API Call and Response capture
            Map response = restTemplate.postForObject("https://sandbox.sslcommerz.com/gwprocess/v4/api.php", map, Map.class);


            System.out.println("DEBUG: SSLCommerz Full Response -> " + response);

            if (response != null && "SUCCESS".equals(response.get("status"))) {
                return (String) response.get("GatewayPageURL");
            } else {
                System.err.println("FAILED REASON: " + (response != null ? response.get("failedreason") : "Empty response from SSLCommerz"));
            }
        } catch (Exception e) {
            System.err.println("ERROR during payment init: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}