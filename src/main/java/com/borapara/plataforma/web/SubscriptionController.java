package com.borapara.plataforma.web;

import com.borapara.plataforma.domain.User;
import com.borapara.plataforma.dto.CheckoutRequest;
import com.borapara.plataforma.dto.CheckoutResponse;
import com.borapara.plataforma.dto.SubscriptionResponse;
import com.borapara.plataforma.service.AuthService;
import com.borapara.plataforma.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final AuthService authService;

    public SubscriptionController(SubscriptionService subscriptionService, AuthService authService) {
        this.subscriptionService = subscriptionService;
        this.authService = authService;
    }

    /** Inicia a assinatura de um plano e devolve a URL de checkout. */
    @PostMapping("/checkout")
    public CheckoutResponse checkout(@AuthenticationPrincipal UserDetails principal,
                                     @Valid @RequestBody CheckoutRequest request) {
        User user = currentUser(principal);
        return subscriptionService.checkout(user, request.getPlanId());
    }

    /** Histórico de assinaturas do usuário autenticado. */
    @GetMapping
    public List<SubscriptionResponse> list(@AuthenticationPrincipal UserDetails principal) {
        User user = currentUser(principal);
        return subscriptionService.listByUser(user).stream().map(SubscriptionResponse::from).toList();
    }

    /** Assinatura atual (mais recente) do usuário. */
    @GetMapping("/me")
    public SubscriptionResponse current(@AuthenticationPrincipal UserDetails principal) {
        return SubscriptionResponse.from(subscriptionService.currentForUser(currentUser(principal)));
    }

    @PostMapping("/cancel")
    public SubscriptionResponse cancel(@AuthenticationPrincipal UserDetails principal) {
        return SubscriptionResponse.from(subscriptionService.cancelForUser(currentUser(principal)));
    }

    private User currentUser(UserDetails principal) {
        return authService.getByEmail(principal.getUsername());
    }
}
