package com.devsu.hackerearth.backend.client.service;

import java.util.List;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.devsu.hackerearth.backend.client.exception.BadRequestException;
import com.devsu.hackerearth.backend.client.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.client.mapper.ClientMapper;
import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;
import com.devsu.hackerearth.backend.client.repository.ClientRepository;

import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
@Transactional
public class ClientServiceImpl implements ClientService {


	private final ClientRepository clientRepository;
	private final ClientMapper mapper;

	public ClientServiceImpl(ClientRepository clientRepository, ClientMapper mapper) {
		this.clientRepository = clientRepository;
		this.mapper = mapper;
	}

	@Override
	public List<ClientDto> getAll() {
		// Get all clients
		return clientRepository.findAll()
				.stream()
				.map(mapper::toDto)
				.collect(Collectors.toList());
	}

	@Override
	public ClientDto getById(Long id) {
		Client client = clientRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Client with ID ::: " + id + " not exist!"));
		return mapper.toDto(client);
	}

	@Override
	public ClientDto create(ClientDto clientDto) {
		// Create client
		validateClientObj(clientDto);
		if (clientRepository.existsByDni(clientDto.getDni())) {
			throw new BadRequestException("Client with DNI ::: " + clientDto.getDni() + " already exist!");
		}

		Client clientToSave = mapper.toEntity(clientDto);
		clientToSave.setId(null);
		return mapper.toDto(clientRepository.save(clientToSave));
	}

	@Override
	public ClientDto update(Long id, ClientDto clientDto) {
		// Update client
		validateClientObj(clientDto);
		Client clientExist = clientRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Client with ID ::: " + id + " not exist!"));
		if (!clientExist.getDni().equals(clientDto.getDni()) && clientRepository.existsByDni(clientDto.getDni())) {
			throw new BadRequestException("Client with DNI ::: " + clientDto.getDni() + " already exist!");
		}
		mapper.updateClient(clientExist, clientDto);
		return mapper.toDto(clientRepository.save(clientExist));
	}

	@Override
	public ClientDto partialUpdate(Long id, PartialClientDto partialClientDto) {
		// Partial update client
		if (id == null)
			throw new BadRequestException("Client ID is required!");

		if (partialClientDto == null)
			throw new BadRequestException("Client Info is required!");

		Client clientExist = clientRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Client with id ::: " + id + " not exist!"));
		
		clientExist.setActive(partialClientDto.isActive());
		return mapper.toDto(clientRepository.save(clientExist));
	}

	@Override
	public void deleteById(Long id) {
		// Delete client
		if (id == null)
			throw new BadRequestException("Client ID is required!");
		Client clientExist = clientRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Client with ID ::: " + id + " not exist!"));
		clientRepository.delete(clientExist);

	}

	private void validateClientObj(ClientDto dto) {
		if (dto == null)
			throw new BadRequestException("Client Info is required!");
	}

}
