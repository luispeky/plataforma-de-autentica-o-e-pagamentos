package com.borapara.plataforma.web;

import com.borapara.plataforma.domain.Subscription;
import com.borapara.plataforma.service.SubscriptionService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Páginas de pagamento.
 *
 * /simulate : usado APENAS no modo simulado (sem credenciais reais). Confirma o
 *             pagamento na hora, ativando a assinatura — substitui o checkout do
 *             Mercado Pago para permitir testar o fluxo de ponta a ponta.
 * /return   : landing para onde o Mercado Pago redireciona após o checkout real.
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentPageController {

    private final SubscriptionService subscriptionService;

    public PaymentPageController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping(value = "/simulate", produces = MediaType.TEXT_HTML_VALUE)
    public String simulate(@RequestParam("ref") String externalId) {
        Subscription subscription = subscriptionService.activateByExternalId(externalId);
        return page("Pagamento aprovado ✅",
                "Sua assinatura do plano <strong>" + escape(subscription.getPlan().getName())
                        + "</strong> está <strong>ativa</strong>."
                        + "<br><small>Modo simulado — nenhum valor foi cobrado.</small>");
    }

    @GetMapping(value = "/return", produces = MediaType.TEXT_HTML_VALUE)
    public String returnFromCheckout() {
        return page("Pagamento em processamento ⏳",
                "Recebemos seu retorno do Mercado Pago. Assim que o pagamento for "
                        + "confirmado, sua assinatura será ativada automaticamente.");
    }

    private String page(String title, String message) {
        return """
                <!doctype html>
                <html lang="pt-br">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>%s</title>
                  <style>
                    body { font-family: system-ui, sans-serif; background:#0f1013; color:#f6f6f7;
                           display:flex; align-items:center; justify-content:center; min-height:100vh; margin:0; }
                    .card { background:#181a1f; border:1px solid #26272e; border-radius:16px;
                            padding:40px; max-width:440px; text-align:center; }
                    h1 { margin:0 0 12px; font-size:22px; }
                    p { color:#c5c6cd; line-height:1.5; }
                  </style>
                </head>
                <body>
                  <div class="card">
                    <h1>%s</h1>
                    <p>%s</p>
                  </div>
                </body>
                </html>
                """.formatted(title, title, message);
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
