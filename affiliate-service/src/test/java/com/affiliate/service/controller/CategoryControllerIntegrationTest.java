package com.affiliate.service.controller;

import com.affiliate.service.dto.request.CategoryRequest;
import com.affiliate.service.repository.CategoryRepository;
import com.fasterxml.jackson.databind.JsonNode;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Exercises CategoryController against the real Spring context, security
 * filter chain, and a Postgres-backed CategoryRepository. Requires a running
 * database matching application.yml (same prerequisite as
 * AffiliateServiceApplicationTests) - it does not use an in-memory substitute.
 */
@SpringBootTest
@AutoConfigureMockMvc
class CategoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CategoryRepository categoryRepository;

    @AfterEach
    void cleanUp() {
        categoryRepository.deleteAll();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_persistsCategory_andReturns201() throws Exception {
        CategoryRequest request = new CategoryRequest("Electronics", null, "All electronics", null, null, null, null);

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Electronics"))
                .andExpect(jsonPath("$.slug").value("electronics"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    @WithMockUser(roles = "VIEWER")
    void create_forbidden_forViewerRole() throws Exception {
        CategoryRequest request = new CategoryRequest("Electronics", null, null, null, null, null, null);

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void create_unauthorized_withoutAuthentication() throws Exception {
        CategoryRequest request = new CategoryRequest("Electronics", null, null, null, null, null, null);

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_returnsValidationError_whenNameBlank() throws Exception {
        CategoryRequest request = new CategoryRequest("", null, null, null, null, null, null);

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_returnsConflict_whenSlugAlreadyExists() throws Exception {
        CategoryRequest first = new CategoryRequest("Electronics", "electronics", null, null, null, null, null);
        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(first)))
                .andExpect(status().isCreated());

        CategoryRequest duplicate = new CategoryRequest("Electronics 2", "electronics", null, null, null, null, null);
        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicate)))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void update_returnsBadRequest_whenReparentingUnderOwnChild() throws Exception {
        UUID parentId = createCategory(new CategoryRequest("Electronics", null, null, null, null, null, null));
        UUID childId = createCategory(new CategoryRequest("Laptops", null, null, null, parentId, null, null));

        CategoryRequest reparent = new CategoryRequest("Electronics", "electronics", null, null, childId, null, null);

        mockMvc.perform(put("/categories/" + parentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reparent)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void delete_removesCategory_andSubsequentGetReturns404() throws Exception {
        UUID id = createCategory(new CategoryRequest("Electronics", null, null, null, null, null, null));

        mockMvc.perform(delete("/categories/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/categories/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getTree_nestsChildCategoriesUnderParent() throws Exception {
        UUID parentId = createCategory(new CategoryRequest("Electronics", null, null, null, null, null, null));
        createCategory(new CategoryRequest("Laptops", null, null, null, parentId, null, null));

        mockMvc.perform(get("/categories/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Electronics"))
                .andExpect(jsonPath("$[0].children[0].name").value("Laptops"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getById_returnsNotFound_whenCategoryDoesNotExist() throws Exception {
        mockMvc.perform(get("/categories/" + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getById_returnsBadRequest_whenIdIsNotAValidUuid() throws Exception {
        mockMvc.perform(get("/categories/not-a-uuid"))
                .andExpect(status().isBadRequest());
    }

    private UUID createCategory(CategoryRequest request) throws Exception {
        String json = mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        JsonNode node = objectMapper.readTree(json);
        return UUID.fromString(node.get("id").asText());
    }
}
