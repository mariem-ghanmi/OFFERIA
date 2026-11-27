// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.controller.gen;

import com.offeria.dto.PageResponse;
import com.offeria.dto.StatusChange;
import com.offeria.dto.gen.*;
import com.offeria.security.AuthUser;
import com.offeria.service.gen.CityCrudService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/cities")
@Tag(name = "Ville")
public class CityController {

    private final CityCrudService service;

    public CityController(CityCrudService service) { this.service = service; }

    @GetMapping
    public PageResponse<CityResponse> list(@RequestParam Map<String, String> params, @AuthenticationPrincipal AuthUser user) {
        return service.list(params, user);
    }

    @GetMapping("/mine")
    public PageResponse<CityResponse> mine(@RequestParam Map<String, String> params, @AuthenticationPrincipal AuthUser user) {
        return service.mine(params, user);
    }

    @GetMapping("/{id}")
    public CityResponse get(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {
        return service.get(id, user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CityResponse create(@Valid @RequestBody CityInput req, @AuthenticationPrincipal AuthUser user) {
        return service.create(req, user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public CityResponse update(@PathVariable Long id, @Valid @RequestBody CityInput req, @AuthenticationPrincipal AuthUser user) {
        return service.update(id, req, user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {
        service.delete(id, user);
    }
}
