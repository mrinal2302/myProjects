package com.interview.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.*;

public class AvatarServiceTest {

    @InjectMocks
    AvatarService service;
    @Mock
    RestTemplate restTemplateMock;

    @Mock
    JsonNode jsonNode= MockedStatic;
    ObjectMapper objectMapper;
    String jsonUrl="https://raw.githubusercontent.com/jermbo/SampleAPIs/014d32b2ad3700aa2371721ab92f8052dbbfc580/server/api/avatar.json";
    @BeforeAll
    public void setup() throws JsonProcessingException {
        ResponseEntity<String> response = new ResponseEntity<>(HttpStatus.OK);
       Mockito.when(restTemplateMock.getForEntity(jsonUrl,String.class)).thenReturn(response);
       Mockito.when(objectMapper.readTree(response.getBody())).thenReturn(jsonNode);
        service.fetchAvatarData();
    }

    List<Map<String,Object>> characterList = new ArrayList<>();

    @Test
    public void findCharacter(){
        String assumName = "Aang";
        Optional<Map<String,Object>> value = service.findCharacter(assumName);
        Assertions.assertTrue(value.isPresent());
    }
}
