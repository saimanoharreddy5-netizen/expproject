package com.eduportal.courseservice.client;

import com.eduportal.courseservice.dto.InstructorDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Feign client: Spring generates an HTTP client implementation for this interface at runtime.
// url = reads from application.yml client.user-service.url
// name = logical service name (used for load balancing when Eureka is added later)
@FeignClient(name = "user-service", url = "${client.user-service.url}")
public interface UserServiceClient {

    @GetMapping("/api/users/internal/{id}")
    InstructorDto getUserById(@PathVariable Long id);
}

