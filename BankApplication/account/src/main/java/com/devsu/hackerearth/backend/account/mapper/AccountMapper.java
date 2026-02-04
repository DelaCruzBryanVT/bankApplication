package com.devsu.hackerearth.backend.account.mapper;

import org.springframework.stereotype.Component;

import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;

@Component
public class AccountMapper {
    public AccountDto toDto(Account account) {
        if (account == null)
            return null;
        return new AccountDto(
                account.getId(),
                account.getNumber(),
                account.getType(),
                account.getInitialAmount(),
                account.isActive(),
                account.getClientId());
    }

    public Account toEntity(AccountDto dto) {
        if (dto == null)
            return null;
        Account account = new Account();
        account.setId(dto.getId());
        account.setNumber(dto.getNumber());
        account.setType(dto.getType());
        account.setInitialAmount(dto.getInitialAmount());
        account.setActive(dto.isActive());
        account.setClientId(dto.getClientId());
        return account;
    }

    public void updateAccount(Account entity, AccountDto dto) {
        entity.setNumber(dto.getNumber());
        entity.setType(dto.getType());
        entity.setInitialAmount(dto.getInitialAmount());
        entity.setActive(dto.isActive());
        entity.setClientId(dto.getClientId());
    }

}
