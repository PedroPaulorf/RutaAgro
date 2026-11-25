package com.rutaagro.service;

import com.rutaagro.dto.CreateTractorRequest;
import com.rutaagro.dto.TractorResponse;
import com.rutaagro.dto.UpdateTractorRequest;
import com.rutaagro.enums.OperationalStatus;
import com.rutaagro.exception.ResourceNotFoundException;
import com.rutaagro.repository.TractorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TractorServiceTest {

    @Autowired
    private TractorService service;

    @Autowired
    private TractorRepository repository;

    @Test
    void createStripsModelAndSetsAwaitingMission() {
        TractorResponse res = service.create(new CreateTractorRequest("  Valtra A950  "));

        assertNotNull(res.id());
        assertEquals("Valtra A950", res.model());
        assertEquals(OperationalStatus.AWAITING_MISSION, res.operationalStatus());
    }

    @Test
    void findByIdReturnsTractor() {
        TractorResponse created = service.create(new CreateTractorRequest("A"));

        assertEquals(created, service.findById(created.id()));
    }

    @Test
    void findByIdUnknownThrows() {
        assertThrows(ResourceNotFoundException.class, () -> service.findById(UUID.randomUUID()));
    }

    @Test
    void updateChangesModelAndStatus() {
        TractorResponse created = service.create(new CreateTractorRequest("Old"));

        TractorResponse updated = service.update(created.id(),
                new UpdateTractorRequest(" New ", OperationalStatus.IN_MAINTENANCE));

        assertEquals("New", updated.model());
        assertEquals(OperationalStatus.IN_MAINTENANCE, updated.operationalStatus());
    }

    @Test
    void updateUnknownThrows() {
        assertThrows(ResourceNotFoundException.class, () -> service.update(UUID.randomUUID(),
                new UpdateTractorRequest("X", OperationalStatus.OFFLINE)));
    }

    @Test
    void deleteIsSoftAndHidesTractor() {
        TractorResponse created = service.create(new CreateTractorRequest("A"));

        service.delete(created.id());
        repository.flush();

        assertTrue(repository.findById(created.id()).orElseThrow().isDeleted());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(created.id()));
        assertTrue(service.findAll().stream().noneMatch(t -> t.id().equals(created.id())));
    }

    @Test
    void deleteTwiceThrows() {
        TractorResponse created = service.create(new CreateTractorRequest("A"));
        service.delete(created.id());

        assertThrows(ResourceNotFoundException.class, () -> service.delete(created.id()));
    }
}
