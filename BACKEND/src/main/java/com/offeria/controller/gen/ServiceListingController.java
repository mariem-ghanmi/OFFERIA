// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.controller.gen;

import com.offeria.dto.PageResponse;
import com.offeria.dto.StatusChange;
import com.offeria.dto.gen.*;
import com.offeria.security.AuthUser;
import com.offeria.service.gen.ServiceListingCrudService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/services")
@Tag(name = "Service")
public class ServiceListingController {

    private final ServiceListingCrudService service;

    public ServiceListingController(ServiceListingCrudService service) { this.service = service; }

    @GetMapping
    public PageResponse<ServiceListingResponse> list(@RequestParam Map<String, String> params, @AuthenticationPrincipal AuthUser user) {
        return service.list(params, user);
    }

    @GetMapping("/mine")
    public PageResponse<ServiceListingResponse> mine(@RequestParam Map<String, String> params, @AuthenticationPrincipal AuthUser user) {
        return service.mine(params, user);
    }

    @GetMapping("/{id}")
    public ServiceListingResponse get(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {
        return service.get(id, user);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceListingResponse create(@Valid @RequestBody ServiceListingInput req, @AuthenticationPrincipal AuthUser user) {
        return service.create(req, user);
    }

    @PutMapping("/{id}")
    public ServiceListingResponse update(@PathVariable Long id, @Valid @RequestBody ServiceListingInput req, @AuthenticationPrincipal AuthUser user) {
        return service.update(id, req, user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {
        service.delete(id, user);
    }

    @PatchMapping("/{id}/status")
    public ServiceListingResponse status(@PathVariable Long id, @Valid @RequestBody StatusChange body, @AuthenticationPrincipal AuthUser user) {
        return service.changeStatus(id, body.status(), user);
    }
}
