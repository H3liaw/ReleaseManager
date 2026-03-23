package com.releasemanager.controller;

import com.releasemanager.dto.DeployRequest;
import com.releasemanager.dto.DeployResponse;
import com.releasemanager.dto.ServiceVersionDto;
import com.releasemanager.service.ReleaseManagerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestController
public class ReleaseManagerController {

    private final ReleaseManagerService releaseManagerService;

    public ReleaseManagerController(ReleaseManagerService releaseManagerService) {
        this.releaseManagerService = releaseManagerService;
    }

    @PostMapping({"/deployPayload", "/deploy"})
    public ResponseEntity<DeployResponse> deploy(@Valid @RequestBody DeployRequest request) {
        int sysVersion = releaseManagerService.deploy(
                request.serviceName(),
                request.serviceVersionNumber());
        return ResponseEntity.ok(new DeployResponse(sysVersion));
    }

    @GetMapping("/services")
    public ResponseEntity<List<ServiceVersionDto>> getServices(
            @RequestParam int systemVersion) {
        List<ServiceVersionDto> services =
                releaseManagerService.getServicesForVersion(systemVersion);
        return ResponseEntity.ok(services);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(message);
    }
}
