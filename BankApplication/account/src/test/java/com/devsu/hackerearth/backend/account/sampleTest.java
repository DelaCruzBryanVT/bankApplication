package com.devsu.hackerearth.backend.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.devsu.hackerearth.backend.account.controller.AccountController;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.service.AccountService;

@SpringBootTest
public class sampleTest {

	private AccountService accountService;
	private AccountController accountController;

	@BeforeEach
	void setParameters() {
		accountService = mock(AccountService.class);
		accountController = new AccountController(accountService);
	}

	/* BUILD OBJECT TO TEST */
	private AccountDto newAccountDto(Long id, boolean isActive) {
		return new AccountDto(
				id,
				"200005",
				"savings",
				0.0,
				true,
				1L);
	}

	/* TEST API GET ALL */
	@Test
	void getAllAccountTest() {
		List<AccountDto> accountDtoList = List.of(newAccountDto(1L, true));
		when(accountService.getAll()).thenReturn(accountDtoList);
		ResponseEntity<List<AccountDto>> response = accountController.getAll();
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(1, response.getBody().size());
	}

	/* TEST API GET account BY ID */
	@Test
	void getAccountByIdTest() {
		AccountDto accountDto = newAccountDto(1L, true);
		when(accountService.getById(1L)).thenReturn(accountDto);
		ResponseEntity<AccountDto> response = accountController.get(1L);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(accountDto, response.getBody());
	}

	/* TEST API CREATE account */
	@Test
	void createAccountTest() {
		AccountDto newaccount = newAccountDto(null, true);
		AccountDto createdaccount = newAccountDto(1L, true);
		when(accountService.create(newaccount)).thenReturn(createdaccount);
		ResponseEntity<AccountDto> response = accountController.create(newaccount);
		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertEquals(createdaccount, response.getBody());
	}

	/* TEST API UPDATE account */
	@Test
	void updatAaccountTest() {
		AccountDto updateaccount = newAccountDto(1L, false);
		when(accountService.update(1L, updateaccount)).thenReturn(updateaccount);
		ResponseEntity<AccountDto> response = accountController.update(1L, updateaccount);
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(updateaccount, response.getBody());
	}

	/* TEST API PARTIAL UPDATE account */
	@Test
	void partialUpdateAccountTest() {
		PartialAccountDto partialAccountDto = new PartialAccountDto(false);
		AccountDto updateaccount = newAccountDto(1L, false);
		when(accountService.partialUpdate(eq(1L), any(PartialAccountDto.class))).thenReturn(updateaccount);
		ResponseEntity<AccountDto> response = accountController.partialUpdate(1L, partialAccountDto);
		assertEquals(HttpStatus.OK, response.getStatusCode());
	}

	/* TEST API DELETE account */
	@Test
	void deleteAccountTest() {
		doNothing().when(accountService).deleteById(1L);
		ResponseEntity<Void> response = accountController.delete(1L);
		assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
		verify(accountService).deleteById(1L);
	}
}
