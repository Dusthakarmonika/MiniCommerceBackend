package com.dusthakarmonika.minicommerce.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.dusthakarmonika.minicommerce.dto.RegisterRequest;
import com.dusthakarmonika.minicommerce.dto.UserRegistrationResponse;
import com.dusthakarmonika.minicommerce.dto.UserRegistrationStatus;
import com.dusthakarmonika.minicommerce.model.Users;
import com.dusthakarmonika.minicommerce.repository.UserRepository;

@Service
public class UsersService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UsersService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserRegistrationResponse registerUser(RegisterRequest request){
        UserRegistrationResponse response =  new UserRegistrationResponse();
        if(userRepository.existsByUserName(request.getUserName())){
            response.setStatus(UserRegistrationStatus.FAILURE);
            response.setMessage("Username already exists");
        }
        else if(userRepository.existsByEmail(request.getEmail())){
            response.setStatus(UserRegistrationStatus.FAILURE);
            response.setMessage("Email already exists");
        }
        else{
            String encodedPassword = passwordEncoder.encode(request.getPassword());
            Users user = new Users(request.getUserName(), request.getEmail(), encodedPassword);
            userRepository.save(user);
            response.setStatus(UserRegistrationStatus.SUCCESS);
            response.setMessage("User registered successfully");
            response.setUsername(user.getUserName());
            response.setEmail(user.getEmail());
        }
    return response;
    }
}
