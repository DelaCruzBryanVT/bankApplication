package com.devsu.hackerearth.backend.account.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.devsu.hackerearth.backend.account.client.ClientRest;
import com.devsu.hackerearth.backend.account.exception.BadRequestException;
import com.devsu.hackerearth.backend.account.exception.InsufficientBalanceExeption;
import com.devsu.hackerearth.backend.account.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.account.mapper.TransactionMapper;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.ClientDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.repository.TransactionRepository;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionMapper mapper;
    private final AccountRepository accountRepository;
    private final ClientRest clientRest;

    public TransactionServiceImpl(
            TransactionRepository transactionRepository,
            TransactionMapper mapper,
            AccountRepository accountRepository,
            ClientRest clientRest) {
        this.transactionRepository = transactionRepository;
        this.mapper = mapper;
        this.accountRepository = accountRepository;
        this.clientRest = clientRest;
    }

    @Override
    public List<TransactionDto> getAll() {
        // Get all transactions
        return transactionRepository.findAll()
                .stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public TransactionDto getById(Long id) {
        // Get transactions by id
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction with ID ::: " + id + " not exist!"));
        return mapper.toDto(transaction);
    }

    @Override
    public TransactionDto create(TransactionDto transactionDto) {
        // Create transaction
        validateTransactiontObj(transactionDto);

        //Get Account
        Account account = accountRepository.findById(transactionDto.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account with ID ::: " + transactionDto.getAccountId() + " not exist!"));
        //Get previous Balance 
        // If Balance > 0 ammount available else Balance initialAmount 
        double previousBalance = transactionRepository
                .findTopByAccountIdOrderByDateDescIdDesc(transactionDto.getAccountId())
                .map(Transaction::getBalance)
                .orElse(account.getInitialAmount());
        //Calculate new Balance
        double newBalance = previousBalance + transactionDto.getAmount();

        if(newBalance < 0){
            throw new InsufficientBalanceExeption("Saldo no disponible");
        }

        //Create new Transaction to Save
        Transaction finalTransaction = new Transaction();
        finalTransaction.setDate(transactionDto.getDate());
        finalTransaction.setAmount(transactionDto.getAmount());
        finalTransaction.setBalance(newBalance);
        finalTransaction.setAccountId(transactionDto.getAccountId());
        finalTransaction.setType(transactionDto.getType());

        //Update Initial ammount
        account.setInitialAmount(newBalance);
        accountRepository.save(account);

        return mapper.toDto(transactionRepository.save(finalTransaction));

    }

    @Override
    public TransactionDto update(Long id, TransactionDto transactionDto) {
        validateTransactiontObj(transactionDto);
        Transaction transactionExist = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction with ID ::: " + id + " not exist!"));

        mapper.updateTransactionEntity(transactionExist, transactionDto);
        return mapper.toDto(transactionRepository.save(transactionExist));
    }

    @Override
    public void deleteById(Long id) {
        if (id == null)
            throw new BadRequestException("Transaction ID is required!");
        Transaction transactionExist = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction with ID ::: " + id + " not exist!"));
        transactionRepository.delete(transactionExist);
    }

    @Override
    public List<BankStatementDto> getAllByAccountClientIdAndDateBetween(Long clientId, Date dateTransactionStart,
            Date dateTransactionEnd) {
        // Report
        if (clientId == null) {
            throw new IllegalArgumentException("Client ID is required!");
        }
        if (dateTransactionStart == null || dateTransactionEnd == null) {
            throw new IllegalArgumentException("Start Date and End Date are required!");
        }
        if (dateTransactionStart.after(dateTransactionEnd)) {
            throw new IllegalArgumentException("Start Date must be less than or equal to End Date!");
        }
        // Get Clients accounts
        List<Account> accountList = accountRepository.findByClientId(clientId);
        if (accountList.isEmpty()) {
            return Collections.emptyList();
        }
        // Get accounts Ids
        List<Long> accountIds = accountList.stream().map(Account::getId).collect(Collectors.toList());
        // Get transactions for accountIds by range
        List<Transaction> transactionList = transactionRepository
                .findByAccountIdInAndDateBetweenOrderByDateAsc(accountIds, dateTransactionStart, dateTransactionEnd);
        // Index account by id
        Map<Long, Account> accountById = accountList.stream()
                .collect(Collectors.toMap(Account::getId, a -> a));

        // Get Client info
        ClientDto clientDto = clientRest.getClientInfo(clientId);

        // Build Report
        List<BankStatementDto> bankStatementDtoList = new ArrayList<>();
        for (Transaction transaction : transactionList) {
            Account account = accountById.get(transaction.getAccountId());
            if (account == null)
                continue;
            BankStatementDto bankStatementDto = new BankStatementDto(
                    transaction.getDate(),
                    clientDto.getName(),
                    account.getNumber(),
                    account.getType(),
                    account.getInitialAmount(),
                    account.isActive(),
                    transaction.getType(),
                    transaction.getAmount(),
                    transaction.getBalance());
            bankStatementDtoList.add(bankStatementDto);

        }
        ;
        return bankStatementDtoList;
    }

    private void validateTransactiontObj(TransactionDto dto) {
        if (dto == null)
            throw new BadRequestException("Transaction Info is required!");
    }
}
