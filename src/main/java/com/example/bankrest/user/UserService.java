package com.example.bankrest.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;


    @Autowired
    private PasswordEncoder passwordEncoder;

    public User registerUser(String userName, String email, String password) {
        if (userRepository.findByEmail(email).isPresent()) {
            return null;
        }
        String encodedPassword = passwordEncoder.encode(password);
        User newUser = new User(userName, email, encodedPassword, "USER");
        return userRepository.save(newUser);
    }
    public User findByUserName(String userName) {
        return userRepository.findByUserName(userName).orElse(null);
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }
    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    // получить всех пользователей (только для админа)
    public java.util.List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // удалить пользователя по id (только для админа)
    public boolean deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            return false;
        }
        userRepository.deleteById(id);
        return true;
    }
}