package org.example.it211_session20_bai4.client;

import org.example.it211_session20_bai4.mdel.dto.CertRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.example.it211_session20_bai4.mdel.dto.CertResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "certificate-service", url = "https://run.mocky.io/v3/YOUR_MOCK_API_ID")
public interface CertificateClient {
    @PostMapping("/generate")
    CertResponse generateCertificate(@RequestBody CertRequest request);
}