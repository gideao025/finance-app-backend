package com.finance.finance_app.service;

import com.finance.finance_app.dto.TransactionRequest;
import com.finance.finance_app.exception.ResourceNotFoundException;
import com.finance.finance_app.model.Transaction;
import com.finance.finance_app.model.User;
import com.finance.finance_app.repository.TransactionRepository;
import com.finance.finance_app.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository repository;
    private final UserRepository userRepository;

    public List<Transaction> findByUsername(String username) {
        User user = findUserByUsername(username);
        return repository.findByUser(user);
    }

    public Transaction findByIdForUser(Long id, String username) {
        User user = findUserByUsername(username);
        return repository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
    }

    public Transaction create(TransactionRequest request, String username) {
        User user = findUserByUsername(username);
        Transaction tx = mapRequestToTransaction(request, user);
        return repository.save(tx);
    }

    public Transaction update(Long id, TransactionRequest request, String username) {
        User user = findUserByUsername(username);
        Transaction existing = repository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

        existing.setDescription(request.getDescription());
        existing.setAmount(request.getAmount());
        existing.setDate(request.getDate());
        existing.setCategory(request.getCategory());

        return repository.save(existing);
    }

    public void delete(Long id, String username) {
        User user = findUserByUsername(username);
        Transaction existing = repository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        repository.delete(existing);
    }

    @Transactional
    public void uploadCsv(InputStream inputStream, String username) throws IOException {
        User user = findUserByUsername(username);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setIgnoreSurroundingSpaces(true)
                     .build()
                     .parse(reader)) {

            for (CSVRecord record : parser) {
                Transaction tx = Transaction.builder()
                        .description(record.get(0))
                        .amount(Double.parseDouble(record.get(1)))
                        .date(parseDate(record.get(2)))
                        .category(record.get(3))
                        .user(user)
                        .build();
                repository.save(tx);
            }
        } catch (ArrayIndexOutOfBoundsException | NumberFormatException | DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid CSV format. Expected columns: description,amount,date,category");
        }
    }

    private LocalDate parseDate(String value) {
        return LocalDate.parse(value);
    }

    private User findUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Transaction mapRequestToTransaction(TransactionRequest request, User user) {
        return Transaction.builder()
                .description(request.getDescription())
                .amount(request.getAmount())
                .date(request.getDate())
                .category(request.getCategory())
                .user(user)
                .build();
    }
}
