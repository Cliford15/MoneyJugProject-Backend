package com.gamit.MoneyJug.Requests;

import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserRequest {

    private String userName;   
    private String firstName; 
    private String middleName;
    private String lastName;  

    @Email(message = "Email should be valid")
    private String email;     

    private String password;  
}