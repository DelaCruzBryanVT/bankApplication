package com.devsu.hackerearth.backend.account;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.List;

import org.h2.command.dml.MergeUsing.When;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.*;

import com.devsu.hackerearth.backend.account.exception.InsufficientBalanceExeption;
import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
public class SampleTransactionReportTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper ObjectMapper;

    @MockBean
    private TransactionService transactionService;

    @Test
    void reporTest() throws Exception {
        BankStatementDto bankStatementDto = new BankStatementDto(
                new Date(),
                "Bryan",
                "589674001",
                "SAVING",
                1000.0,
                true,
                "DEBIT",
                50.0,
                950.0);

        when(transactionService.getAllByAccountClientIdAndDateBetween(eq(1L), any(Date.class), any(Date.class)))
                .thenReturn(List.of(bankStatementDto));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .get("/api/transactions/clients/1/report")
                .param("dateTransactionStart", "2026-01-01")
                .param("dateTransactionEnd", "2026-01-31"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$[0].client")
                        .value("Bryan"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .jsonPath("$[0].accountNumber").value("589674001"));
    }

    @Test
    void balanceInsufficient() throws Exception {
        when(transactionService.create(any(TransactionDto.class)))
        .thenThrow(new InsufficientBalanceExeption("Saldo no disponible"));

        TransactionDto transactionDto = new TransactionDto(
                null,
                new Date(0),
                "DEBIT",
                -900.0,
                100.0,
                1L);

        String requestBody = ObjectMapper.writeValueAsString(transactionDto);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isConflict())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .jsonPath("$.message").value("Saldo no disponible"));

    }

}
