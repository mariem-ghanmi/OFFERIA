package com.offeria.controller;

import com.offeria.dto.gen.ReviewResponse;
import com.offeria.enums.ReviewOperationType;
import com.offeria.security.AuthUser;
import com.offeria.service.ReviewService;
import com.offeria.service.gen.ReviewCrudService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
@Tag(name = "Avis (écriture)")
public class ReviewActionsController {
    public record CreateReview(@NotNull ReviewOperationType operationType, @NotNull Long operationId, @NotNull @Min(1) @Max(5) Integer rating,
                               @Size(max = 3000) String commentText) {}
    public record UpdateReview(@NotNull @Min(1) @Max(5) Integer rating, @Size(max = 3000) String commentText) {}
    public record ReplyRequest(@NotBlank @Size(max = 2000) String reply) {}

    private final ReviewService service;
    private final ReviewCrudService crud;

    public ReviewActionsController(ReviewService service, ReviewCrudService crud) {
        this.service = service;
        this.crud = crud;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@Valid @RequestBody CreateReview r, @AuthenticationPrincipal AuthUser u) {
        return crud.present(service.create(u.id(), r.operationType(), r.operationId(), r.rating(), r.commentText()), u);
    }

    @PutMapping("/{id}")
    public ReviewResponse update(@PathVariable Long id, @Valid @RequestBody UpdateReview r, @AuthenticationPrincipal AuthUser u) {
        return crud.present(service.update(u.id(), id, r.rating(), r.commentText()), u);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) { service.remove(u.id(), u.isAdmin(), id); }

    @PostMapping("/{id}/reply")
    public ReviewResponse reply(@PathVariable Long id, @Valid @RequestBody ReplyRequest r, @AuthenticationPrincipal AuthUser u) {
        return crud.present(service.reply(u.id(), id, r.reply()), u);
    }
}
