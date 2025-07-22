package com.interview.controller;

import com.interview.service.AvatarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController()
@RequestMapping("/api")
public class AvatarController {
    @Autowired
    AvatarService service;

    @GetMapping("/character/{characterName}")
    public ResponseEntity findCharacter(@PathVariable("characterName") String characterName){
        System.out.println("Inside controller" );
        return service.findCharacter(characterName).map(ResponseEntity::ok)
                .orElseGet(()->ResponseEntity.notFound().build());
    }
//http://8080/avatar/character/Aang
}
