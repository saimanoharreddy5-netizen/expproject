package com.eduportal.enrollmentservice.client;

import com.eduportal.enrollmentservice.dto.CourseInfoDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "course-service", url = "${client.course-service.url}")
public interface CourseServiceClient {

    @GetMapping("/api/courses/{id}")
    CourseInfoDto getCourseById(@PathVariable Long id);
}
