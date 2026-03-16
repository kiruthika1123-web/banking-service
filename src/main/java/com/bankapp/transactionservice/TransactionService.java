package com.bankapp.transactionservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;
import java.util.Optional;
@Service
public class TransactionService
{
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private AccountClient accountClient;

    public String transferMoney(@RequestBody TransferRequest request) {
        Optional<Transaction> existing = transactionRepository.findByTransactionRef(request.getTransactionRef());
        if (existing.isPresent()) {
            return "Transaction already processed";
        }
        Transaction transaction = new Transaction();
        transaction.setTransactionRef(request.getTransactionRef());
        transaction.setFromAccountId(request.getFromAccountId());
        transaction.setToAccountId(request.getToAccountId());
        transaction.setAmount(request.getAmount());
        transaction.setStatus("PENDING");
        transaction.setCreatedAt(LocalDateTime.now());
        transactionRepository.save(transaction);

        try {

            // 3️⃣ Debit sender account
            accountClient.withdraw(request.getFromAccountId(), request.getAmount());

            transaction.setStatus("DEBIT_SUCCESS");
            transactionRepository.save(transaction);

            // 4️⃣ Credit receiver account
            accountClient.deposit(request.getToAccountId(), request.getAmount());

            transaction.setStatus("SUCCESS");
            transactionRepository.save(transaction);

            return "Transaction Successful";

        } catch (Exception e) {

            // 5️⃣ Compensation (Saga rollback)
            accountClient.deposit(request.getFromAccountId(), request.getAmount());;

            transaction.setStatus("REFUNDED");
            transactionRepository.save(transaction);

            return "Transaction Failed - Amount Refunded";
        }
    }

}
