package com.offeria.controller;

import com.offeria.entity.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import com.offeria.security.AuthUser;
import com.offeria.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/** Devis, propositions d'échange et demandes de dons (workflows à états). */
@RestController
@Tag(name = "Devis, échanges et dons")
public class CircularController {
    public record QuoteCreate(@NotNull Long serviceId, @NotBlank @Size(max = 3000) String message, LocalDate desiredDate) {}
    public record QuoteRespond(@NotNull @DecimalMin("0") BigDecimal price, @Size(max = 3000) String response) {}
    public record QuoteDto(Long id, Long serviceId, String serviceTitle, Long requesterId, String requesterName, Long providerUserId, String message,
                           LocalDate desiredDate, String status, BigDecimal quotedPrice, String response, LocalDateTime createdAt) {}
    public record ProposalCreate(@NotNull Long exchangeId, @NotNull Long proposedProductId, @Size(max = 2000) String message) {}
    public record ProposalDto(Long id, Long exchangeId, String exchangeTitle, Long proposerId, String proposerName, Long proposedProductId,
                              String proposedProductTitle, String message, String status, LocalDateTime createdAt) {}
    public record DonationRequestCreate(@NotNull Long donationId, @Size(max = 2000) String message) {}
    public record DonationRequestDto(Long id, Long donationId, String donationTitle, Long requesterId, String requesterName, String message,
                                     String status, LocalDateTime createdAt) {}

    private final QuoteService quoteService;
    private final CircularService circular;
    private final QuoteRequestRepository quotes;
    private final ServiceListingRepository services;
    private final ExchangeOfferRepository exchanges;
    private final ExchangeProposalRepository proposals;
    private final DonationRepository donations;
    private final DonationRequestRepository donationRequests;
    private final ProductRepository products;
    private final UserService userService;

    public CircularController(QuoteService quoteService, CircularService circular, QuoteRequestRepository quotes, ServiceListingRepository services,
                              ExchangeOfferRepository exchanges, ExchangeProposalRepository proposals, DonationRepository donations,
                              DonationRequestRepository donationRequests, ProductRepository products, UserService userService) {
        this.quoteService = quoteService;
        this.circular = circular;
        this.quotes = quotes;
        this.services = services;
        this.exchanges = exchanges;
        this.proposals = proposals;
        this.donations = donations;
        this.donationRequests = donationRequests;
        this.products = products;
        this.userService = userService;
    }

    // ---------------- devis
    @PostMapping("/api/quotes")
    @ResponseStatus(HttpStatus.CREATED)
    public QuoteDto createQuote(@Valid @RequestBody QuoteCreate r, @AuthenticationPrincipal AuthUser u) {
        return quoteDto(List.of(quoteService.create(u.id(), r.serviceId(), r.message(), r.desiredDate()))).get(0);
    }

    @GetMapping("/api/quotes/mine")
    public List<QuoteDto> myQuotes(@AuthenticationPrincipal AuthUser u) { return quoteDto(quotes.findByRequesterIdOrderByCreatedAtDesc(u.id())); }

    @GetMapping("/api/quotes/received")
    public List<QuoteDto> receivedQuotes(@AuthenticationPrincipal AuthUser u) { return quoteDto(quotes.findByProviderUserIdOrderByCreatedAtDesc(u.id())); }

    @PostMapping("/api/quotes/{id}/respond")
    public QuoteDto respond(@PathVariable Long id, @Valid @RequestBody QuoteRespond r, @AuthenticationPrincipal AuthUser u) {
        return quoteDto(List.of(quoteService.respond(u.id(), id, r.price(), r.response()))).get(0);
    }

    @PostMapping("/api/quotes/{id}/accept")
    public QuoteDto acceptQuote(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) { return quoteDto(List.of(quoteService.decide(u.id(), id, true))).get(0); }

    @PostMapping("/api/quotes/{id}/decline")
    public QuoteDto declineQuote(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) { return quoteDto(List.of(quoteService.decide(u.id(), id, false))).get(0); }

    @PostMapping("/api/quotes/{id}/close")
    public QuoteDto closeQuote(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) { return quoteDto(List.of(quoteService.close(u.id(), id))).get(0); }

    // ---------------- échanges
    @PostMapping("/api/exchange-proposals")
    @ResponseStatus(HttpStatus.CREATED)
    public ProposalDto propose(@Valid @RequestBody ProposalCreate r, @AuthenticationPrincipal AuthUser u) {
        return proposalDto(List.of(circular.propose(u.id(), r.exchangeId(), r.proposedProductId(), r.message()))).get(0);
    }

    @GetMapping("/api/exchange-proposals/mine")
    public List<ProposalDto> myProposals(@AuthenticationPrincipal AuthUser u) { return proposalDto(proposals.findByProposerIdOrderByCreatedAtDesc(u.id())); }

    @GetMapping("/api/exchange-proposals/received")
    public List<ProposalDto> receivedProposals(@AuthenticationPrincipal AuthUser u) {
        List<Long> ids = exchanges.findByOwnerId(u.id()).stream().map(ExchangeOffer::getId).toList();
        return ids.isEmpty() ? List.of() : proposalDto(proposals.findByExchangeIdIn(ids));
    }

    /** Propositions reçues pour UN échange : réservé au propriétaire de l'échange. */
    @GetMapping("/api/exchanges/{id}/proposals")
    public List<ProposalDto> proposalsOfExchange(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) {
        ExchangeOffer x = exchanges.findById(id).filter(e -> e.getOwnerId().equals(u.id())).orElseThrow(() -> com.offeria.exception.ApiException.notFound("Échange"));
        return proposalDto(proposals.findByExchangeId(x.getId()));
    }

    /** Demandes reçues pour UN don : réservé au propriétaire du don. */
    @GetMapping("/api/donations/{id}/requests")
    public List<DonationRequestDto> requestsOfDonation(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) {
        Donation d = donations.findById(id).filter(x -> x.getOwnerId().equals(u.id())).orElseThrow(() -> com.offeria.exception.ApiException.notFound("Don"));
        return donationDto(donationRequests.findByDonationId(d.getId()));
    }

    @PostMapping("/api/exchange-proposals/{id}/accept")
    public ProposalDto acceptProposal(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) { return proposalDto(List.of(circular.decideProposal(u.id(), id, true))).get(0); }

    @PostMapping("/api/exchange-proposals/{id}/reject")
    public ProposalDto rejectProposal(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) { return proposalDto(List.of(circular.decideProposal(u.id(), id, false))).get(0); }

    @PostMapping("/api/exchange-proposals/{id}/withdraw")
    public ProposalDto withdrawProposal(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) { return proposalDto(List.of(circular.withdrawProposal(u.id(), id))).get(0); }

    // ---------------- dons
    @PostMapping("/api/donation-requests")
    @ResponseStatus(HttpStatus.CREATED)
    public DonationRequestDto requestDonation(@Valid @RequestBody DonationRequestCreate r, @AuthenticationPrincipal AuthUser u) {
        return donationDto(List.of(circular.requestDonation(u.id(), r.donationId(), r.message()))).get(0);
    }

    @GetMapping("/api/donation-requests/mine")
    public List<DonationRequestDto> myDonationRequests(@AuthenticationPrincipal AuthUser u) { return donationDto(donationRequests.findByRequesterIdOrderByCreatedAtDesc(u.id())); }

    @GetMapping("/api/donation-requests/received")
    public List<DonationRequestDto> receivedDonationRequests(@AuthenticationPrincipal AuthUser u) {
        List<Long> ids = donations.findByOwnerId(u.id()).stream().map(Donation::getId).toList();
        return ids.isEmpty() ? List.of() : donationDto(donationRequests.findByDonationIdIn(ids));
    }

    @PostMapping("/api/donation-requests/{id}/accept")
    public DonationRequestDto acceptDonation(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) { return donationDto(List.of(circular.decideDonation(u.id(), id, true))).get(0); }

    @PostMapping("/api/donation-requests/{id}/reject")
    public DonationRequestDto rejectDonation(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) { return donationDto(List.of(circular.decideDonation(u.id(), id, false))).get(0); }

    @PostMapping("/api/donation-requests/{id}/withdraw")
    public DonationRequestDto withdrawDonation(@PathVariable Long id, @AuthenticationPrincipal AuthUser u) { return donationDto(List.of(circular.withdrawDonation(u.id(), id))).get(0); }

    // ---------------- mapping
    private List<QuoteDto> quoteDto(List<QuoteRequest> list) {
        if (list.isEmpty()) return List.of();
        Map<Long, String> titles = services.findAllById(list.stream().map(QuoteRequest::getServiceId).collect(Collectors.toSet())).stream().collect(Collectors.toMap(ServiceListing::getId, ServiceListing::getTitle));
        Map<Long, String> names = userService.displayNames(list.stream().map(QuoteRequest::getRequesterId).collect(Collectors.toSet()));
        return list.stream().map(q -> new QuoteDto(q.getId(), q.getServiceId(), titles.get(q.getServiceId()), q.getRequesterId(), names.get(q.getRequesterId()),
                q.getProviderUserId(), q.getMessage(), q.getDesiredDate(), q.getStatus().name(), q.getQuotedPrice(), q.getResponse(), q.getCreatedAt())).toList();
    }

    private List<ProposalDto> proposalDto(List<ExchangeProposal> list) {
        if (list.isEmpty()) return List.of();
        Map<Long, String> ex = exchanges.findAllById(list.stream().map(ExchangeProposal::getExchangeId).collect(Collectors.toSet())).stream().collect(Collectors.toMap(ExchangeOffer::getId, ExchangeOffer::getTitle));
        Map<Long, String> pr = products.findAllById(list.stream().map(ExchangeProposal::getProposedProductId).collect(Collectors.toSet())).stream().collect(Collectors.toMap(Product::getId, Product::getTitle));
        Map<Long, String> names = userService.displayNames(list.stream().map(ExchangeProposal::getProposerId).collect(Collectors.toSet()));
        return list.stream().map(p -> new ProposalDto(p.getId(), p.getExchangeId(), ex.get(p.getExchangeId()), p.getProposerId(), names.get(p.getProposerId()),
                p.getProposedProductId(), pr.get(p.getProposedProductId()), p.getMessage(), p.getStatus().name(), p.getCreatedAt())).toList();
    }

    private List<DonationRequestDto> donationDto(List<DonationRequest> list) {
        if (list.isEmpty()) return List.of();
        Map<Long, String> titles = donations.findAllById(list.stream().map(DonationRequest::getDonationId).collect(Collectors.toSet())).stream().collect(Collectors.toMap(Donation::getId, Donation::getTitle));
        Map<Long, String> names = userService.displayNames(list.stream().map(DonationRequest::getRequesterId).collect(Collectors.toSet()));
        return list.stream().map(r -> new DonationRequestDto(r.getId(), r.getDonationId(), titles.get(r.getDonationId()), r.getRequesterId(), names.get(r.getRequesterId()),
                r.getMessage(), r.getStatus().name(), r.getCreatedAt())).toList();
    }
}
