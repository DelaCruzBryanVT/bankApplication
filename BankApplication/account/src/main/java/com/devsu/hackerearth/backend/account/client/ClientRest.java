package com.devsu.hackerearth.backend.account.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.devsu.hackerearth.backend.account.model.dto.ClientDto;

@Component
public class ClientRest {
    
    private final RestTemplate restClient;
    public ClientRest(RestTemplate restClient){
        this.restClient = restClient;
    }

    public ClientDto getClientInfo(Long clientId){
        String url = "http://localhost:8001/api/clients/"+ clientId;
        return restClient.getForObject(url, ClientDto.class);
    }
}
