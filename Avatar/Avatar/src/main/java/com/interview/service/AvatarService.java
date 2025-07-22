package com.interview.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interview.CharacterModel;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AvatarService {

    String jsonUrl="https://raw.githubusercontent.com/jermbo/SampleAPIs/014d32b2ad3700aa2371721ab92f8052dbbfc580/server/api/avatar.json";
    private RestTemplate restTemplate;
    List<Map<String,Object>> characterList;

    private AvatarService(){
        this.restTemplate =new RestTemplate();
    }
    @PostConstruct
    public void fetchAvatarData() throws JsonProcessingException {
        ResponseEntity<String> response = restTemplate.getForEntity(jsonUrl,String.class);
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode node = objectMapper.readTree(response.getBody());
        characterList =objectMapper.convertValue(node.get("characters"), new TypeReference<List>() {
        });
        System.out.println("Checking list:::"+characterList);

    }
    public Optional<Map<String,Object>> findCharacter(String characterName){
        System.out.println("Inside findCharacter");
        return characterList.stream().filter((c)->c.get("name").toString().equalsIgnoreCase(characterName)).findFirst();
    }
}
