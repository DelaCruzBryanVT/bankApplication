package com.devsu.hackerearth.backend.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.devsu.hackerearth.backend.client.controller.ClientController;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;
import com.devsu.hackerearth.backend.client.service.ClientService;

@SpringBootTest
public class sampleTest {

    private ClientService clientService;
    private ClientController clientController;

    @BeforeEach
    void setParameters() {
        clientService = mock(ClientService.class);
        clientController = new ClientController(clientService);
    }

    /* BUILD OBJECT TO TEST */
    private ClientDto newClientDto(Long id, boolean isActive) {
        return new ClientDto(
                id,
                "DNI",
                "Name",
                "Password",
                "Gender",
                25,
                "Address",
                "0979267988",
                true);
    }

    /* TEST API GET ALL */
    @Test
    void getAllClientTest() {
        List<ClientDto> clientDtoList = List.of(newClientDto(1L, true));
        when(clientService.getAll()).thenReturn(clientDtoList);
        ResponseEntity<List<ClientDto>> response = clientController.getAll();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    /* TEST API GET CLIENT BY ID */
    @Test
    void getClientByIdTest() {
        ClientDto clientDto = newClientDto(1L, true);
        when(clientService.getById(1L)).thenReturn(clientDto);
        ResponseEntity<ClientDto> response = clientController.get(1L);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(clientDto, response.getBody());
    }

    /* TEST API CREATE CLIENT */
    @Test
    void createClientTest() {
        ClientDto newClient = newClientDto(null, true);
        ClientDto createdClient = newClientDto(1L, true);
        when(clientService.create(newClient)).thenReturn(createdClient);
        ResponseEntity<ClientDto> response = clientController.create(newClient);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(createdClient, response.getBody());
    }

    /* TEST API UPDATE CLIENT */
    @Test
    void updateClientTest() {
        ClientDto updateClient = newClientDto(1L, false);
        when(clientService.update(1L, updateClient)).thenReturn(updateClient);
        ResponseEntity<ClientDto> response = clientController.update(1L, updateClient);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(updateClient, response.getBody());
    }

    /* TEST API PARTIAL UPDATE CLIENT */
    @Test
    void partialUpdateClientTest() {
        PartialClientDto partialClientDto = new PartialClientDto(false);
        ClientDto updateClient = newClientDto(1L, false);
        when(clientService.partialUpdate(eq(1L), any(PartialClientDto.class))).thenReturn(updateClient);
        ResponseEntity<ClientDto> response = clientController.partialUpdate(1L, partialClientDto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    /* TEST API DELETE CLIENT */
    @Test
    void deleteClientTest() {
        doNothing().when(clientService).deleteById(1L);
        ResponseEntity<Void> response = clientController.delete(1L);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(clientService).deleteById(1L);
    }
}
