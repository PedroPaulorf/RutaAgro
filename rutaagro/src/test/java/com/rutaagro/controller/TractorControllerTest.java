package com.rutaagro.controller;

import com.rutaagro.dto.CreateTractorRequest;
import com.rutaagro.dto.TractorResponse;
import com.rutaagro.dto.UpdateTractorRequest;
import com.rutaagro.enums.OperationalStatus;
import com.rutaagro.exception.ResourceNotFoundException;
import com.rutaagro.service.TractorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TractorController.class)
class TractorControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TractorService service;

    private final UUID id = UUID.randomUUID();

    @Test
    void createReturns201WithLocation() throws Exception {
        when(service.create(any(CreateTractorRequest.class)))
                .thenReturn(new TractorResponse(id, "John Deere 6M", OperationalStatus.AWAITING_MISSION));

        mvc.perform(post("/tractors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"model\":\"John Deere 6M\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/tractors/" + id)))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.model").value("John Deere 6M"))
                .andExpect(jsonPath("$.operationalStatus").value("AWAITING_MISSION"));
    }

    @Test
    void createWithBlankModelReturns400() throws Exception {
        mvc.perform(post("/tractors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"model\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.model").value("The model is mandatory"));

        verify(service, never()).create(any());
    }

    @Test
    void createWithMalformedJsonReturns400() throws Exception {
        mvc.perform(post("/tractors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{model:"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Malformed request body"));
    }

    @Test
    void listReturns200() throws Exception {
        when(service.findAll()).thenReturn(List.of(
                new TractorResponse(id, "A", OperationalStatus.AWAITING_MISSION),
                new TractorResponse(UUID.randomUUID(), "B", OperationalStatus.IN_OPERATION)));

        mvc.perform(get("/tractors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void findByIdReturns200() throws Exception {
        when(service.findById(id))
                .thenReturn(new TractorResponse(id, "A", OperationalStatus.OFFLINE));

        mvc.perform(get("/tractors/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.operationalStatus").value("OFFLINE"));
    }

    @Test
    void findByIdNotFoundReturns404() throws Exception {
        when(service.findById(id)).thenThrow(new ResourceNotFoundException("Tractor not found: " + id));

        mvc.perform(get("/tractors/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Tractor not found: " + id));
    }

    @Test
    void findByIdWithInvalidUuidReturns400() throws Exception {
        mvc.perform(get("/tractors/{id}", "not-a-uuid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateReturns200() throws Exception {
        when(service.update(eq(id), any(UpdateTractorRequest.class)))
                .thenReturn(new TractorResponse(id, "New", OperationalStatus.IN_MAINTENANCE));

        mvc.perform(put("/tractors/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"model\":\"New\",\"operationalStatus\":\"IN_MAINTENANCE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("New"))
                .andExpect(jsonPath("$.operationalStatus").value("IN_MAINTENANCE"));
    }

    @Test
    void updateWithoutStatusReturns400() throws Exception {
        mvc.perform(put("/tractors/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"model\":\"New\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.operationalStatus").exists());
    }

    @Test
    void deleteReturns204() throws Exception {
        mvc.perform(delete("/tractors/{id}", id))
                .andExpect(status().isNoContent());

        verify(service).delete(id);
    }

    @Test
    void deleteNotFoundReturns404() throws Exception {
        doThrow(new ResourceNotFoundException("Tractor not found: " + id)).when(service).delete(id);

        mvc.perform(delete("/tractors/{id}", id))
                .andExpect(status().isNotFound());
    }
}
