package com.borapara.plataforma.web;

import com.borapara.plataforma.dto.PlanResponse;
import com.borapara.plataforma.service.PlanService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @GetMapping
    public List<PlanResponse> list() {
        return planService.listActive().stream().map(PlanResponse::from).toList();
    }

    @GetMapping("/{id}")
    public PlanResponse getById(@PathVariable Long id) {
        return PlanResponse.from(planService.findById(id));
    }
}
