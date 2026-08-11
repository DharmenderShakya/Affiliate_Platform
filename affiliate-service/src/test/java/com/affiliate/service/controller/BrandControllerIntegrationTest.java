package com.affiliate.service.controller;

import com.affiliate.service.dto.request.BrandRequest;
import com.affiliate.service.repository.BrandRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Exercises BrandController against the real Spring context, security filter
 * chain, and a Postgres-backed BrandRepository. Requires a running database
 * matching application.yml (same prerequisite as
 * AffiliateServiceApplicationTests) - it does not use an in-memory substitute.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BrandControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BrandRepository brandRepository;

    @AfterEach
    void cleanUp() {
        brandRepository.deleteAll();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_persistsBrand_andReturns201() throws Exception {
        BrandRequest request = new BrandRequest("Nike", null, "Just Do It", null, null, "https://nike.com", null, null, null, null, null, null, null);

        mockMvc.perform(post("/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Nike"))
                .andExpect(jsonPath("$.slug").value("nike"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    @WithMockUser(roles = "VIEWER")
    void create_forbidden_forViewerRole() throws Exception {
        BrandRequest request = new BrandRequest("Nike", null, null, null, null, null, null, null, null, null, null, null, null);

        mockMvc.perform(post("/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void create_unauthorized_withoutAuthentication() throws Exception {
        BrandRequest request = new BrandRequest("Nike", null, null, null, null, null, null, null, null, null, null, null, null);

        mockMvc.perform(post("/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_returnsValidationError_whenNameBlank() throws Exception {
        BrandRequest request = new BrandRequest("", null, null, null, null, null, null, null, null, null, null, null, null);

        mockMvc.perform(post("/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_returnsBadRequest_whenLogoUrlIsNotAnImage() throws Exception {
        BrandRequest request = new BrandRequest("Nike", null, null,
                "https://example.com/logo.pdf", null, null, null, null, null, null, null, null, null);

        mockMvc.perform(post("/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_returnsConflict_whenSlugAlreadyExists() throws Exception {
        BrandRequest first = new BrandRequest("Nike", "nike", null, null, null, null, null, null, null, null, null, null, null);
        mockMvc.perform(post("/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(first)))
                .andExpect(status().isCreated());

        BrandRequest duplicate = new BrandRequest("Nike Inc.", "nike", null, null, null, null, null, null, null, null, null, null, null);
        mockMvc.perform(post("/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicate)))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void delete_removesBrand_andSubsequentGetReturns404() throws Exception {
        UUID id = createBrand(new BrandRequest("Nike", null, null, null, null, null, null, null, null, null, null, null, null));

        mockMvc.perform(delete("/brands/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/brands/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getById_returnsNotFound_whenBrandDoesNotExist() throws Exception {
        mockMvc.perform(get("/brands/" + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getById_returnsBadRequest_whenIdIsNotAValidUuid() throws Exception {
        mockMvc.perform(get("/brands/not-a-uuid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAll_returnsCreatedBrands() throws Exception {
        createBrand(new BrandRequest("Nike", null, null, null, null, null, null, null, null, null, null, null, null));
        createBrand(new BrandRequest("Adidas", null, null, null, null, null, null, null, null, null, null, null, null));

        mockMvc.perform(get("/brands"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    private UUID createBrand(BrandRequest request) throws Exception {
        String json = mockMvc.perform(post("/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return UUID.fromString(objectMapper.readTree(json).get("id").asText());
    }
}
