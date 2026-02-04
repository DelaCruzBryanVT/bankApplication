package com.devsu.hackerearth.backend.client.mapper;

import org.springframework.stereotype.Component;

import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;

@Component
public class ClientMapper {
 
    public ClientDto toDto(Client entity){
        if(entity == null) return null; 
        return new ClientDto(
            entity.getId(),
            entity.getDni(),
            entity.getName(),
            entity.getPassword(),
            entity.getGender(),
            entity.getAge(),
            entity.getAddress(),
            entity.getPhone(),
            entity.isActive()
        );
    }

    public Client toEntity(ClientDto dto){
        if(dto == null) return null; 
            Client cli = new Client();
            cli.setId(dto.getId());
            cli.setDni(dto.getDni());
            cli.setName(dto.getName());
            cli.setPassword(dto.getPassword());
            cli.setGender(dto.getGender());
            cli.setAge(dto.getAge());
            cli.setAddress(dto.getAddress());
            cli.setPhone(dto.getPhone());
            cli.setActive(dto.isActive());
            return cli;
    }

    public void updateClient(Client cli, ClientDto dto){
        cli.setDni(dto.getDni());
        cli.setName(dto.getName());
        cli.setPassword(dto.getPassword());
        cli.setGender(dto.getGender());
        cli.setAge(dto.getAge());
        cli.setAddress(dto.getAddress());
        cli.setPhone(dto.getPhone());
        cli.setActive(dto.isActive());
    }
    
}
