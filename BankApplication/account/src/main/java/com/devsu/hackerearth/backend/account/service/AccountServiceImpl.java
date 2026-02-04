package com.devsu.hackerearth.backend.account.service;

import java.util.List;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.devsu.hackerearth.backend.account.exception.BadRequestException;
import com.devsu.hackerearth.backend.account.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.account.mapper.AccountMapper;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper mapper;

    public AccountServiceImpl(AccountRepository accountRepository, AccountMapper mapper) {
        this.accountRepository = accountRepository;
        this.mapper = mapper;
    }

    @Override
    public List<AccountDto> getAll() {
        // Get all accounts
        return accountRepository.findAll()
                .stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public AccountDto getById(Long id) {
        // Get accounts by id
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account with ID ::: " + id + " not exist!"));
        return mapper.toDto(account);
    }

    @Override
    public AccountDto create(AccountDto accountDto) {
        // Create account
        validateAccountObj(accountDto);
        if (accountRepository.existsByNumber(accountDto.getNumber())) {
            throw new BadRequestException("Account with number ::: " + accountDto.getNumber() + " already exist!");
        }

        Account accountToSave = mapper.toEntity(accountDto);
        accountToSave.setId(null);
        return mapper.toDto(accountRepository.save(accountToSave));
    }

    @Override
    public AccountDto update(Long id, AccountDto accountDto) {
        // Update account
        validateAccountObj(accountDto);
        Account accountExist = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account with ID ::: " + id + " not exist!"));
        if (!accountExist.getNumber().equals(accountDto.getNumber())
                && accountRepository.existsByNumber(accountDto.getNumber())) {
            throw new BadRequestException("Account with number ::: " + accountDto.getNumber() + " already exist!");
        }
        mapper.updateAccount(accountExist, accountDto);
        return mapper.toDto(accountRepository.save(accountExist));
    }

    @Override
    public AccountDto partialUpdate(Long id, PartialAccountDto partialAccountDto) {
        // Partial update account
        if (id == null)
            throw new BadRequestException("Account ID is required!");

        if (partialAccountDto == null)
            throw new BadRequestException("Account Info is required!");

        Account accountExist = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account with id ::: " + id + " not exist!"));

        accountExist.setActive(partialAccountDto.isActive());
        return mapper.toDto(accountRepository.save(accountExist));
    }

    @Override
    public void deleteById(Long id) {
        // Delete account
        if (id == null)
            throw new BadRequestException("Account ID is required!");
        Account accountExist = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account with ID ::: " + id + " not exist!"));
        accountRepository.delete(accountExist);
    }

    private void validateAccountObj(AccountDto dto) {
        if (dto == null)
            throw new BadRequestException("Account Info is required!");
    }
}
