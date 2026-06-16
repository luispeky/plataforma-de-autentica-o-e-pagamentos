package com.borapara.plataforma.service;

import com.borapara.plataforma.domain.Plan;
import com.borapara.plataforma.exception.ResourceNotFoundException;
import com.borapara.plataforma.repository.PlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlanService {

    private final PlanRepository planRepository;

    public PlanService(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @Transactional(readOnly = true)
    public List<Plan> listActive() {
        return planRepository.findByActiveTrueOrderByPriceCentsAsc();
    }

    @Transactional(readOnly = true)
    public Plan findById(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plano não encontrado: id " + id));
    }
}
