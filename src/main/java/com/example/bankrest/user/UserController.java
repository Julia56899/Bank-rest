package com.example.bankrest.user;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;


    @PostMapping("/register")
    public User register(@RequestBody UserDTO userDTO) {
        User newUser = userService.registerUser(
                userDTO.getUserName(),
                userDTO.getEmail(),
                userDTO.getPassword()
        );
        if (newUser == null) {
            throw new RuntimeException("User already exists");
        }
        return newUser;
    }

    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
        User user = userService.findById(id);
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        return user;
    }

    @GetMapping("/username/{username}")
    public User getUserByUsername(@PathVariable String userName) {
        User user = userService.findByUserName(userName);
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        return user;
    }
}
