package com.affiliate.service.controller;

import com.affiliate.service.dto.response.StoreHomeResponse;
import com.affiliate.service.service.StoreHomeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Unauthenticated aggregate endpoint that powers affiliate-store's home
 * page in a single round trip. Every section it returns is already
 * filtered to active/published data - see StoreHomeServiceImpl.
 */
@RestController
@RequestMapping("/store")
@RequiredArgsConstructor
@Tag(name = "Storefront Home", description = "Anonymous, aggregated read endpoint for affiliate-store's home page")
public class StoreHomeController {

    private final StoreHomeService storeHomeService;

    @GetMapping("/home")
    @Operation(summary = "Get the storefront home page payload",
            description = "Banners, featured/trending products, top categories, popular brands, and the latest "
                    + "blog/buying-guide/comparison previews - everything the home page renders, in one call.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Home page payload returned")
    })
    public ResponseEntity<StoreHomeResponse> getHome() {
        return ResponseEntity.ok(storeHomeService.getHome());
    }
}
