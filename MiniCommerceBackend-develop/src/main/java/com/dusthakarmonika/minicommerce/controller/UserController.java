package com.dusthakarmonika.minicommerce.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dusthakarmonika.minicommerce.dto.RegisterRequest;
import com.dusthakarmonika.minicommerce.dto.UserRegistrationResponse;
import com.dusthakarmonika.minicommerce.services.UsersService;

@RestController 
@RequestMapping ("/api/auth")
public class UserController {

    private final UsersService userService;

    public UserController(UsersService userService) {
        this.userService = userService;
    }

    @PostMapping ("/register")
    public UserRegistrationResponse regiterUser(@RequestBody RegisterRequest request){
        return userService.registerUser(request);
    }

}
