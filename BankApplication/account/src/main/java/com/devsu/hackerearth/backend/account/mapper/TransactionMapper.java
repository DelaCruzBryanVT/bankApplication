package com.devsu.hackerearth.backend.account.mapper;

import org.springframework.stereotype.Component;

import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;

@Component
public class TransactionMapper {

    public TransactionDto toDto(Transaction transaction) {
        if (transaction == null)
            return null;
        return new TransactionDto(
                transaction.getId(),
                transaction.getDate(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getBalance(),
                transaction.getAccountId());
    }

    public Transaction toEntity(TransactionDto dto) {
        if (dto == null)
            return null;
        Transaction transaction = new Transaction();
        transaction.setId(dto.getId());
        transaction.setDate(dto.getDate());
        transaction.setType(dto.getType());
        transaction.setAmount(dto.getAmount());
        transaction.setBalance(dto.getBalance());
        transaction.setAccountId(dto.getAccountId());
        return transaction;
    }

    public void updateTransactionEntity(Transaction entity, TransactionDto dto) {
        entity.setDate(dto.getDate());
        entity.setType(dto.getType());
        entity.setAmount(dto.getAmount());
        entity.setBalance(dto.getBalance());
        entity.setAccountId(dto.getAccountId());
    }
}
