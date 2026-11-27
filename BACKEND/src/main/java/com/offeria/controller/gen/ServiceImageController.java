// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.controller.gen;

import com.offeria.dto.PageResponse;
import com.offeria.dto.StatusChange;
import com.offeria.dto.gen.*;
import com.offeria.security.AuthUser;
import com.offeria.service.gen.ServiceImageCrudService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/service-images")
@Tag(name = "Photo service")
public class ServiceImageController {

    private final ServiceImageCrudService service;

    public ServiceImageController(ServiceImageCrudService service) { this.service = service; }

    @GetMapping
    public PageResponse<ServiceImageResponse> list(@RequestParam Map<String, String> params, @AuthenticationPrincipal AuthUser user) {
        return service.list(params, user);
    }

    @GetMapping("/mine")
    public PageResponse<ServiceImageResponse> mine(@RequestParam Map<String, String> params, @AuthenticationPrincipal AuthUser user) {
        return service.mine(params, user);
    }

    @GetMapping("/{id}")
    public ServiceImageResponse get(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {
        return service.get(id, user);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceImageResponse create(@Valid @RequestBody ServiceImageInput req, @AuthenticationPrincipal AuthUser user) {
        return service.create(req, user);
    }

    @PutMapping("/{id}")
    public ServiceImageResponse update(@PathVariable Long id, @Valid @RequestBody ServiceImageInput req, @AuthenticationPrincipal AuthUser user) {
        return service.update(id, req, user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {
        service.delete(id, user);
    }
}
