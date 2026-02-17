package com.javaorai.scheduler.controller;

import com.javaorai.common.api.ApiResponse;
import com.javaorai.scheduler.model.JobRecord;
import com.javaorai.scheduler.service.JobOrchestratorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai/jobs")
public class JobController {

    private final JobOrchestratorService orchestratorService;

    public JobController(JobOrchestratorService orchestratorService) {
        this.orchestratorService = orchestratorService;
    }

    @PostMapping("/trigger")
    public ApiResponse<JobRecord> trigger(@RequestParam(defaultValue = "javaweb+ai") String topic) {
        return ApiResponse.ok(orchestratorService.trigger(topic));
    }

    @GetMapping("/{jobId}")
    public ApiResponse<JobRecord> detail(@PathVariable String jobId) {
        return ApiResponse.ok(orchestratorService.find(jobId));
    }
}
