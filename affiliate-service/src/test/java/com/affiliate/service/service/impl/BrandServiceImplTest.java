package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.BrandRequest;
import com.affiliate.service.dto.response.BrandResponse;
import com.affiliate.service.entity.Brand;
import com.affiliate.service.exception.BrandAlreadyExistsException;
import com.affiliate.service.exception.BrandNotFoundException;
import com.affiliate.service.exception.InvalidImageUrlException;
import com.affiliate.service.mapper.BrandMapper;
import com.affiliate.service.repository.BrandRepository;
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
class BrandServiceImplTest {

    @Mock
    private BrandRepository brandRepository;

    @Spy
    private BrandMapper brandMapper = new BrandMapper();

    @InjectMocks
    private BrandServiceImpl brandService;

    @Test
    void create_usesExplicitSlug_whenProvidedAndUnique() {
        BrandRequest request = new BrandRequest("Nike", "nike", null, null, null, null, null, null, null, null, null, null, null);
        when(brandRepository.existsBySlug("nike")).thenReturn(false);
        when(brandRepository.save(any(Brand.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BrandResponse response = brandService.create(request);

        assertThat(response.name()).isEqualTo("Nike");
        assertThat(response.slug()).isEqualTo("nike");
        assertThat(response.active()).isTrue();
        assertThat(response.displayOrder()).isZero();
    }

    @Test
    void create_throws_whenExplicitSlugAlreadyExists() {
        BrandRequest request = new BrandRequest("Nike", "nike", null, null, null, null, null, null, null, null, null, null, null);
        when(brandRepository.existsBySlug("nike")).thenReturn(true);

        assertThatThrownBy(() -> brandService.create(request))
                .isInstanceOf(BrandAlreadyExistsException.class);

        verify(brandRepository, never()).save(any());
    }

    @Test
    void create_generatesSlugFromName_whenSlugBlank() {
        BrandRequest request = new BrandRequest("Under Armour", " ", null, null, null, null, null, null, null, null, null, null, null);
        when(brandRepository.findBySlug("under-armour")).thenReturn(Optional.empty());
        when(brandRepository.save(any(Brand.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BrandResponse response = brandService.create(request);

        assertThat(response.slug()).isEqualTo("under-armour");
    }

    @Test
    void create_appendsSuffix_whenGeneratedSlugCollides() {
        BrandRequest request = new BrandRequest("Nike", null, null, null, null, null, null, null, null, null, null, null, null);
        Brand existing = Brand.builder().name("Nike").slug("nike").build();
        existing.setId(UUID.randomUUID());

        when(brandRepository.findBySlug("nike")).thenReturn(Optional.of(existing));
        when(brandRepository.findBySlug("nike-2")).thenReturn(Optional.empty());
        when(brandRepository.save(any(Brand.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BrandResponse response = brandService.create(request);

        assertThat(response.slug()).isEqualTo("nike-2");
    }

    @Test
    void create_throws_whenLogoUrlIsNotAnImage() {
        BrandRequest request = new BrandRequest("Nike", "nike", null,
                "https://example.com/logo.pdf", null, null, null, null, null, null, null, null, null);

        assertThatThrownBy(() -> brandService.create(request))
                .isInstanceOf(InvalidImageUrlException.class)
                .hasMessageContaining("logoUrl");

        verify(brandRepository, never()).save(any());
    }

    @Test
    void create_throws_whenBannerUrlIsNotAnImage() {
        BrandRequest request = new BrandRequest("Nike", "nike", null,
                null, "https://example.com/banner", null, null, null, null, null, null, null, null);

        assertThatThrownBy(() -> brandService.create(request))
                .isInstanceOf(InvalidImageUrlException.class)
                .hasMessageContaining("bannerUrl");

        verify(brandRepository, never()).save(any());
    }

    @Test
    void create_succeeds_whenLogoAndBannerUrlsAreValidImages() {
        BrandRequest request = new BrandRequest("Nike", "nike", null,
                "https://cdn.example.com/nike/logo.PNG", "https://cdn.example.com/nike/banner.webp?v=2",
                null, null, null, null, null, null, null, null);
        when(brandRepository.existsBySlug("nike")).thenReturn(false);
        when(brandRepository.save(any(Brand.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BrandResponse response = brandService.create(request);

        assertThat(response.logoUrl()).endsWith("logo.PNG");
        assertThat(response.bannerUrl()).endsWith("banner.webp?v=2");
    }

    @Test
    void update_throws_whenBrandNotFound() {
        UUID id = UUID.randomUUID();
        when(brandRepository.findById(id)).thenReturn(Optional.empty());

        BrandRequest request = new BrandRequest("Nike", "nike", null, null, null, null, null, null, null, null, null, null, null);

        assertThatThrownBy(() -> brandService.update(id, request))
                .isInstanceOf(BrandNotFoundException.class);
    }

    @Test
    void update_updatesFields_whenValid() {
        UUID id = UUID.randomUUID();
        Brand brand = Brand.builder().name("Nike").slug("nike").build();
        brand.setId(id);
        when(brandRepository.findById(id)).thenReturn(Optional.of(brand));
        when(brandRepository.save(any(Brand.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BrandRequest request = new BrandRequest("Nike Inc.", "nike", "Updated description",
                null, null, "https://nike.com", null, null, null, null, null, 5, false);

        BrandResponse response = brandService.update(id, request);

        assertThat(response.name()).isEqualTo("Nike Inc.");
        assertThat(response.description()).isEqualTo("Updated description");
        assertThat(response.websiteUrl()).isEqualTo("https://nike.com");
        assertThat(response.displayOrder()).isEqualTo(5);
        assertThat(response.active()).isFalse();
    }

    @Test
    void update_throws_whenUpdatedLogoUrlIsNotAnImage() {
        UUID id = UUID.randomUUID();
        Brand brand = Brand.builder().name("Nike").slug("nike").build();
        brand.setId(id);
        when(brandRepository.findById(id)).thenReturn(Optional.of(brand));

        BrandRequest request = new BrandRequest("Nike", "nike", null,
                "https://example.com/logo.exe", null, null, null, null, null, null, null, null, null);

        assertThatThrownBy(() -> brandService.update(id, request))
                .isInstanceOf(InvalidImageUrlException.class);

        verify(brandRepository, never()).save(any());
    }

    @Test
    void delete_removesBrand_whenFound() {
        UUID id = UUID.randomUUID();
        Brand brand = Brand.builder().name("Nike").slug("nike").build();
        brand.setId(id);
        when(brandRepository.findById(id)).thenReturn(Optional.of(brand));

        brandService.delete(id);

        verify(brandRepository, times(1)).delete(brand);
    }

    @Test
    void delete_throws_whenNotFound() {
        UUID id = UUID.randomUUID();
        when(brandRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> brandService.delete(id))
                .isInstanceOf(BrandNotFoundException.class);
    }

    @Test
    void getById_throws_whenNotFound() {
        UUID id = UUID.randomUUID();
        when(brandRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> brandService.getById(id))
                .isInstanceOf(BrandNotFoundException.class);
    }

    @Test
    void getAll_returnsMappedList() {
        Brand nike = Brand.builder().name("Nike").slug("nike").build();
        nike.setId(UUID.randomUUID());
        Brand adidas = Brand.builder().name("Adidas").slug("adidas").build();
        adidas.setId(UUID.randomUUID());

        when(brandRepository.findAllByOrderByDisplayOrderAsc()).thenReturn(List.of(nike, adidas));

        List<BrandResponse> result = brandService.getAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(BrandResponse::name).containsExactly("Nike", "Adidas");
    }
}
