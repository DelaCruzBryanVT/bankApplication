package com.devsu.hackerearth.backend.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.devsu.hackerearth.backend.account.controller.TransactionController;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.service.TransactionService;

@Component
public class SampleTestTransaction {

    private TransactionService transactionService;
    private TransactionController transactionController;

    @BeforeEach
    void setUpParameters() {
        transactionService = Mockito.mock(TransactionService.class);
        transactionController = new TransactionController(transactionService);
    }

    @Test
    void getAllTransactionTest() {
        TransactionDto dtoToSaveFirst = new TransactionDto(1L, new Date(0), "CREDIT", 10.0, 110.0, 99L);
        TransactionDto dtoToSaveSecond = new TransactionDto(1L, new Date(0), "DEBIT", 10.0, 110.0, 99L);
        when(transactionService.getAll()).thenReturn(List.of(dtoToSaveFirst, dtoToSaveSecond));
        ResponseEntity<List<TransactionDto>> response = transactionController.getAll();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(1L, response.getBody().get(0).getId());
    }

    @Test
    void getTransactionByIdTest() {
        TransactionDto dtoToFind = new TransactionDto(10L, new Date(0), "CREDIT", 10.0, 110.0, 99L);
        when(transactionService.getById(10L)).thenReturn(dtoToFind);
        ResponseEntity<TransactionDto> response = transactionController.get(10L);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("CREDIT", response.getBody().getType());
        assertEquals(99L, response.getBody().getAccountId());
    }

    @Test
    void createTransactionTest() {
        TransactionDto dtoToSave = new TransactionDto(null, new Date(0), "DEBIT", 10.0, 110.0, 99L);
        TransactionDto dtoSaved = new TransactionDto(1L, new Date(0), "DEBIT", 10.0, 110.0, 99L);
        when(transactionService.create(dtoToSave)).thenReturn(dtoSaved);
        ResponseEntity<TransactionDto> response = transactionController.create(dtoToSave);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("DEBIT", response.getBody().getType());
        assertEquals(99L, response.getBody().getAccountId());
    }

    @Test
    void updateTransactionTest() {
        Long id = 12L;
        TransactionDto dtoToUpdate = new TransactionDto(null, new Date(0), "DEBIT", 10.0, 110.0, 99L);
        TransactionDto dtoUpdated = new TransactionDto(12L, new Date(0), "DEBIT", 10.0, 110.0, 99L);
        when(transactionService.update(id, dtoToUpdate)).thenReturn(dtoUpdated);
        ResponseEntity<TransactionDto> response = transactionController.update(id, dtoToUpdate);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(12L, response.getBody().getId());
        assertEquals("DEBIT", response.getBody().getType());
        assertEquals(99L, response.getBody().getAccountId());
    }

    @Test
    void deleteTransactionTest() {
        Long id = 7L;
        doNothing().when(transactionService).deleteById(id);
        ResponseEntity<Void> response = transactionController.delete(id);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(transactionService).deleteById(id);
    }

}
