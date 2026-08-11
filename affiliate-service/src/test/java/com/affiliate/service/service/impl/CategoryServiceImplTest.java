package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.CategoryRequest;
import com.affiliate.service.dto.response.CategoryResponse;
import com.affiliate.service.entity.Category;
import com.affiliate.service.exception.CategoryAlreadyExistsException;
import com.affiliate.service.exception.CategoryNotFoundException;
import com.affiliate.service.exception.InvalidCategoryHierarchyException;
import com.affiliate.service.mapper.CategoryMapper;
import com.affiliate.service.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Spy
    private CategoryMapper categoryMapper = new CategoryMapper();

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    void create_usesExplicitSlug_whenProvidedAndUnique() {
        CategoryRequest request = new CategoryRequest("Laptops", "laptops", null, null, null, null, null);
        when(categoryRepository.existsBySlug("laptops")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse response = categoryService.create(request);

        assertThat(response.name()).isEqualTo("Laptops");
        assertThat(response.slug()).isEqualTo("laptops");
        assertThat(response.active()).isTrue();
        assertThat(response.displayOrder()).isZero();
    }

    @Test
    void create_throws_whenExplicitSlugAlreadyExists() {
        CategoryRequest request = new CategoryRequest("Laptops", "laptops", null, null, null, null, null);
        when(categoryRepository.existsBySlug("laptops")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.create(request))
                .isInstanceOf(CategoryAlreadyExistsException.class);

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void create_generatesSlugFromName_whenSlugBlank() {
        CategoryRequest request = new CategoryRequest("Home & Garden", "  ", null, null, null, null, null);
        when(categoryRepository.findBySlug("home-garden")).thenReturn(Optional.empty());
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse response = categoryService.create(request);

        assertThat(response.slug()).isEqualTo("home-garden");
    }

    @Test
    void create_appendsSuffix_whenGeneratedSlugCollides() {
        CategoryRequest request = new CategoryRequest("Laptops", null, null, null, null, null, null);
        Category existing = Category.builder().name("Laptops").slug("laptops").build();
        existing.setId(UUID.randomUUID());

        when(categoryRepository.findBySlug("laptops")).thenReturn(Optional.of(existing));
        when(categoryRepository.findBySlug("laptops-2")).thenReturn(Optional.empty());
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse response = categoryService.create(request);

        assertThat(response.slug()).isEqualTo("laptops-2");
    }

    @Test
    void create_throws_whenParentNotFound() {
        UUID parentId = UUID.randomUUID();
        CategoryRequest request = new CategoryRequest("Laptops", "laptops", null, null, parentId, null, null);
        when(categoryRepository.findById(parentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.create(request))
                .isInstanceOf(CategoryNotFoundException.class);
    }

    @Test
    void update_throws_whenCategoryIsSetAsOwnParent() {
        UUID id = UUID.randomUUID();
        Category category = Category.builder().name("Laptops").slug("laptops").build();
        category.setId(id);
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));

        CategoryRequest request = new CategoryRequest("Laptops", "laptops", null, null, id, null, null);

        assertThatThrownBy(() -> categoryService.update(id, request))
                .isInstanceOf(InvalidCategoryHierarchyException.class);
    }

    @Test
    void update_throws_whenNewParentIsADescendant() {
        UUID parentId = UUID.randomUUID();
        UUID childId = UUID.randomUUID();

        Category parent = Category.builder().name("Electronics").slug("electronics").build();
        parent.setId(parentId);

        Category child = Category.builder().name("Laptops").slug("laptops").parent(parent).build();
        child.setId(childId);

        when(categoryRepository.findById(parentId)).thenReturn(Optional.of(parent));
        when(categoryRepository.findById(childId)).thenReturn(Optional.of(child));

        // Attempt to make "Electronics" a child of its own child "Laptops".
        CategoryRequest request = new CategoryRequest("Electronics", "electronics", null, null, childId, null, null);

        assertThatThrownBy(() -> categoryService.update(parentId, request))
                .isInstanceOf(InvalidCategoryHierarchyException.class);
    }

    @Test
    void update_clearsParent_whenParentIdOmitted() {
        UUID id = UUID.randomUUID();
        Category parent = Category.builder().name("Electronics").slug("electronics").build();
        parent.setId(UUID.randomUUID());

        Category category = Category.builder().name("Laptops").slug("laptops").parent(parent).build();
        category.setId(id);

        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CategoryRequest request = new CategoryRequest("Laptops", "laptops", null, null, null, null, null);

        CategoryResponse response = categoryService.update(id, request);

        assertThat(response.parentId()).isNull();
    }

    @Test
    void update_throws_whenCategoryNotFound() {
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        CategoryRequest request = new CategoryRequest("Laptops", "laptops", null, null, null, null, null);

        assertThatThrownBy(() -> categoryService.update(id, request))
                .isInstanceOf(CategoryNotFoundException.class);
    }

    @Test
    void delete_removesCategory_whenFound() {
        UUID id = UUID.randomUUID();
        Category category = Category.builder().name("Laptops").slug("laptops").build();
        category.setId(id);
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));

        categoryService.delete(id);

        verify(categoryRepository, times(1)).delete(category);
    }

    @Test
    void delete_throws_whenNotFound() {
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.delete(id))
                .isInstanceOf(CategoryNotFoundException.class);
    }

    @Test
    void getTree_nestsChildrenUnderTheirParent() {
        Category root = Category.builder().name("Electronics").slug("electronics").displayOrder(0).build();
        root.setId(UUID.randomUUID());

        Category child = Category.builder().name("Laptops").slug("laptops").parent(root).displayOrder(0).build();
        child.setId(UUID.randomUUID());

        Category grandchild = Category.builder().name("Gaming Laptops").slug("gaming-laptops").parent(child).displayOrder(0).build();
        grandchild.setId(UUID.randomUUID());

        when(categoryRepository.findAllByOrderByDisplayOrderAsc()).thenReturn(List.of(root, child, grandchild));

        List<CategoryResponse> tree = categoryService.getTree();

        assertThat(tree).hasSize(1);
        CategoryResponse rootResponse = tree.get(0);
        assertThat(rootResponse.name()).isEqualTo("Electronics");
        assertThat(rootResponse.children()).hasSize(1);
        assertThat(rootResponse.children().get(0).name()).isEqualTo("Laptops");
        assertThat(rootResponse.children().get(0).children()).hasSize(1);
        assertThat(rootResponse.children().get(0).children().get(0).name()).isEqualTo("Gaming Laptops");
    }
}
