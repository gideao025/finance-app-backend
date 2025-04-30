package com.finance.finance_app.service;

import com.finance.finance_app.model.Transaction;
import com.finance.finance_app.model.User;
import com.finance.finance_app.repository.TransactionRepository;
import com.finance.finance_app.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository repository;
    private final UserRepository userRepository;

    public List<Transaction> findByUsername(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        return repository.findByUser(user);
    }

    public void save(Transaction tx) {
        repository.save(tx);
    }

    @Transactional
    public void uploadCsv(InputStream inputStream, String username) throws IOException {
        User user = userRepository.findByUsername(username).orElseThrow();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",");
                Transaction tx = Transaction.builder()
                        .description(fields[0])
                        .amount(Double.parseDouble(fields[1]))
                        .date(LocalDate.parse(fields[2]))
                        .category(fields[3])
                        .user(user)
                        .build();
                repository.save(tx);
            }
        }
    }
}
