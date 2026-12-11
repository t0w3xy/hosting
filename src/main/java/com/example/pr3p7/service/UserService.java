package com.example.pr3p7.service;

import com.example.pr3p7.model.UserModel;
import com.example.pr3p7.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public UserModel addUser(UserModel user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("Пользователь с таким именем уже существует");
        }
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Пользователь с таким email уже существует");
        }
        return userRepository.save(user);
    }
    public UserModel getById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public Optional<UserModel> findById(Long id) {
        return userRepository.findById(id);
    }

    public List<UserModel> findAll() {
        return userRepository.findAll();
    }

    public UserModel findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    public UserModel findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public UserModel updateUser(UserModel user) {
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public List<UserModel> findByRole(String role) {
        return userRepository.findByRolesContaining(role);
    }

    public List<UserModel> findByUsernameContaining(String username) {
        return userRepository.findByUsernameContainingIgnoreCase(username);
    }

    public void addRoleToUser(Long userId, String role) {
        UserModel user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.addRole(role);
            userRepository.save(user);
        }
    }

    public void removeRoleFromUser(Long userId, String role) {
        UserModel user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.removeRole(role);
            userRepository.save(user);
        }
    }

    public boolean hasRole(Long userId, String role) {
        UserModel user = userRepository.findById(userId).orElse(null);
        return user != null && user.hasRole(role);
    }
}