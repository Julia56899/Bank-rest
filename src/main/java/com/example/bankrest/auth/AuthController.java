package com.example.bankrest.auth;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.example.bankrest.user.User;
import com.example.bankrest.user.UserService;

@RestController
@RequestMapping("auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // регистрация
    @PostMapping("/register")
    public String register(@RequestBody LoginRequest request) {
        User user = userService.findByEmail(request.getEmail());
        if (user != null) {
            return "User already exists";
        }

        User newUser = userService.registerUser(
              request.getUserName(),
                request.getEmail(),
                request.getPassword()
        );

        String token = jwtService.generateToken(newUser.getEmail(), newUser.getRole());
        return token;
    }

    // вход
    @PostMapping("/login")
    public String login(@RequestBody LoginRequest request) {
        User user = userService.findByEmail(request.getEmail());
        if (user == null) {
            return "User not found";
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return "Wrong password";
        }

        String token = jwtService.generateToken(user.getEmail(), user.getRole());
        return token;
    }
}