package com.finance.finance_app.controller;

import com.finance.finance_app.dto.TransactionRequest;
import com.finance.finance_app.model.Transaction;
import com.finance.finance_app.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService service;

    @GetMapping
    public List<Transaction> list(@AuthenticationPrincipal UserDetails user) {
        return service.findByUsername(user.getUsername());
    }

    @GetMapping("/{id}")
    public Transaction getById(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        return service.findByIdForUser(id, user.getUsername());
    }

    @PostMapping
    public ResponseEntity<Transaction> create(@Valid @RequestBody TransactionRequest request,
                                              @AuthenticationPrincipal UserDetails user) {
        Transaction created = service.create(request, user.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public Transaction update(@PathVariable Long id,
                              @Valid @RequestBody TransactionRequest request,
                              @AuthenticationPrincipal UserDetails user) {
        return service.update(id, request, user.getUsername());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        service.delete(id, user.getUsername());
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> upload(@RequestParam("file") MultipartFile file,
                                       @AuthenticationPrincipal UserDetails user) throws IOException {
        service.uploadCsv(file.getInputStream(), user.getUsername());
        return ResponseEntity.ok().build();
    }
}
