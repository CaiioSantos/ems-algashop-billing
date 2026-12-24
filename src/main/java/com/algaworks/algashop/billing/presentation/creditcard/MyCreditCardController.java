package com.algaworks.algashop.billing.presentation.creditcard;

import com.algaworks.algashop.billing.application.creditcard.management.CreditCardManagementService;
import com.algaworks.algashop.billing.application.creditcard.management.TokenizedCreditCardInput;
import com.algaworks.algashop.billing.application.creditcard.query.CreditCardOutput;
import com.algaworks.algashop.billing.application.creditcard.query.CreditCardQueryService;
import com.algaworks.algashop.billing.application.security.SecurityChecks;
import com.algaworks.algashop.billing.infrastructure.security.SecurityAnnotations;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers/me/credit-cards")
@RequiredArgsConstructor
public class MyCreditCardController {

    private final CreditCardManagementService creditCardManagementService;
    private final CreditCardQueryService creditCardQueryService;
    private final SecurityChecks securityChecks;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityAnnotations.CanWriteMyCreditCards
    public CreditCardOutput register(@RequestBody @Valid TokenizedCreditCardInput input) {
        input.setCustomerId(securityChecks.getAuthenticatedUserId());
        UUID creditCardId = creditCardManagementService.register(input);
        return creditCardQueryService.findOne(input.getCustomerId(), creditCardId);
    }

    @GetMapping
    @SecurityAnnotations.CanReadMyCreditCards
    public List<CreditCardOutput> findAllByCustomerId() {
        UUID customerId = securityChecks.getAuthenticatedUserId();
        return creditCardQueryService.findByCustomer(customerId);
    }

    @GetMapping("/{creditCardId}")
    @SecurityAnnotations.CanReadMyCreditCards
    public CreditCardOutput findOne(@PathVariable UUID creditCardId) {
        UUID customerId = securityChecks.getAuthenticatedUserId();
        return creditCardQueryService.findOne(customerId, creditCardId);
    }

    @DeleteMapping("/{creditCardId}")
    @SecurityAnnotations.CanWriteMyCreditCards
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable UUID creditCardId) {
        UUID customerId = securityChecks.getAuthenticatedUserId();
        creditCardManagementService.delete(customerId, creditCardId);
    }
}
