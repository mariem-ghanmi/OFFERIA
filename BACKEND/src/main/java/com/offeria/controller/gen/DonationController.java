// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.controller.gen;

import com.offeria.dto.PageResponse;
import com.offeria.dto.StatusChange;
import com.offeria.dto.gen.*;
import com.offeria.security.AuthUser;
import com.offeria.service.gen.DonationCrudService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/donations")
@Tag(name = "Don")
public class DonationController {

    private final DonationCrudService service;

    public DonationController(DonationCrudService service) { this.service = service; }

    @GetMapping
    public PageResponse<DonationResponse> list(@RequestParam Map<String, String> params, @AuthenticationPrincipal AuthUser user) {
        return service.list(params, user);
    }

    @GetMapping("/mine")
    public PageResponse<DonationResponse> mine(@RequestParam Map<String, String> params, @AuthenticationPrincipal AuthUser user) {
        return service.mine(params, user);
    }

    @GetMapping("/{id}")
    public DonationResponse get(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {
        return service.get(id, user);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DonationResponse create(@Valid @RequestBody DonationInput req, @AuthenticationPrincipal AuthUser user) {
        return service.create(req, user);
    }

    @PutMapping("/{id}")
    public DonationResponse update(@PathVariable Long id, @Valid @RequestBody DonationInput req, @AuthenticationPrincipal AuthUser user) {
        return service.update(id, req, user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {
        service.delete(id, user);
    }

    @PatchMapping("/{id}/status")
    public DonationResponse status(@PathVariable Long id, @Valid @RequestBody StatusChange body, @AuthenticationPrincipal AuthUser user) {
        return service.changeStatus(id, body.status(), user);
    }
}
