package com.example.kafka.payload;


import lombok.*;

@Data
@NoArgsConstructor
@Setter
@Getter
@ToString
public class User {
    private int id;
    private String firstName;
    private String lastName;
}
