
package dev.kayquemiguel.aegis.security.api;

import dev.kayquemiguel.aegis.security.application.SecurityAuditService;
import dev.kayquemiguel.aegis.security.application.SecurityAuditReadPort;
import dev.kayquemiguel.aegis.security.application.SecurityAuditService.InvalidAuditQueryException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/audit")
public class SecurityAuditController {

    private final SecurityAuditService service;

    public SecurityAuditController(
            SecurityAuditService service
    ) {
        this.service = service;
    }

    @GetMapping
    public SecurityAuditReadPort.AuditPage list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String action
    ) {
        try {
            return service.findEvents(
                    page,
                    size,
                    actor,
                    action
            );
        } catch (InvalidAuditQueryException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage(),
                    exception
            );
        }
    }
}
