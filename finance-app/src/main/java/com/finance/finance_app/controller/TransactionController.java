package com.finance.finance_app.controller;

import com.finance.finance_app.model.Transaction;
import com.finance.finance_app.service.TransactionService;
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

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file,
                                    @AuthenticationPrincipal UserDetails user) throws IOException {
        service.uploadCsv(file.getInputStream(), user.getUsername());
        return ResponseEntity.ok().build();
    }
}