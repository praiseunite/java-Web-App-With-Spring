// ============================================================
// SNIPPET 01: WebClient Configuration (Reading a Flux)
// ============================================================
// This code belongs in the COURSE-SERVICE.
// It uses WebClient to connect to the FASTNEWS-SERVICE and
// continuously read the non-blocking stream of data.
// ============================================================

package com.aptech.courseservice.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class NewsListenerService {

    // 1. Get the URL from environment variables
    // Local fallback is port 8081 (where fastnews-service runs locally)
    // Cloud URL will be set in Railway: http://fastnews-service.railway.internal:8081
    @Value("${FASTNEWS_SERVICE_URL:http://localhost:8081}")
    private String newsUrl;

    // 2. @PostConstruct runs this method ONE TIME immediately after the Spring server starts
    @PostConstruct
    public void listenToNews() {
        
        System.out.println("🎧 Attempting to connect to FastNews stream at: " + newsUrl);

        // 3. Create the WebClient pointed at the target service
        WebClient client = WebClient.create(newsUrl);

        // 4. Make the request
        client.get()
              .uri("/api/news/live")
              .retrieve()
              // 5. Tell WebClient to expect a Flux (a stream) of Strings
              .bodyToFlux(String.class)
              
              // 6. Subscribe to the stream!
              // This happens asynchronously. The main server thread moves on immediately.
              // Whenever a new item arrives from the network, the 'news ->' lambda runs.
              .subscribe(
                  news -> System.out.println("🚨 Received News from Network: " + news),
                  error -> System.err.println("❌ Stream Error: " + error.getMessage()),
                  () -> System.out.println("✅ Stream completed.") // Only runs if stream closes
              );
              
        System.out.println("🚀 WebClient is listening in the background. Server startup continuing...");
    }
}
