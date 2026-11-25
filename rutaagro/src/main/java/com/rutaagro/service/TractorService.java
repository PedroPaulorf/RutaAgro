package com.rutaagro.service;

import com.rutaagro.dto.CreateTractorRequest;
import com.rutaagro.dto.TractorResponse;
import com.rutaagro.dto.UpdateTractorRequest;
import com.rutaagro.enums.OperationalStatus;
import com.rutaagro.exception.ResourceNotFoundException;
import com.rutaagro.model.Tractor;
import com.rutaagro.repository.TractorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TractorService {

    private final TractorRepository repository;

    public TractorService(TractorRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public TractorResponse create(CreateTractorRequest request) {
        Tractor tractor = new Tractor(
                request.model().strip(),
                OperationalStatus.AWAITING_MISSION);

        return toResponse(repository.save(tractor));
    }

    @Transactional(readOnly = true)
    public List<TractorResponse> findAll() {
        return repository.findAllByDeletedFalse()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TractorResponse findById(UUID id) {
        return toResponse(getActive(id));
    }

    @Transactional
    public TractorResponse update(UUID id, UpdateTractorRequest request) {
        Tractor tractor = getActive(id);
        tractor.setModel(request.model().strip());
        tractor.setOperationalStatus(request.operationalStatus());
        return toResponse(repository.saveAndFlush(tractor));
    }

    @Transactional
    public void delete(UUID id) {
        Tractor tractor = getActive(id);
        tractor.setDeleted(true);
    }

    private Tractor getActive(UUID id) {
        return repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tractor not found: " + id));
    }

    private TractorResponse toResponse(Tractor tractor) {
        return new TractorResponse(
                tractor.getId(),
                tractor.getModel(),
                tractor.getOperationalStatus());
    }
}
