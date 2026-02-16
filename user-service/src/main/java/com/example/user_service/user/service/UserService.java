package com.example.user_service.user.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.user_service.user.entity.UserEntity;
import com.example.user_service.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // CREATE USER
    public Map<String, Object> createUser(UserEntity user) {

        Map<String, Object> response = new HashMap<>();

        if (user.getId() != null)
            return error(response, "ID should not be provided", HttpStatus.BAD_REQUEST);

        if (user.getName() == null || user.getName().length() < 3 || user.getName().length() > 20)
            return error(response, "Name must be between 3 and 20 characters", HttpStatus.BAD_REQUEST);

        if (user.getUserName() == null || userRepository.existsByUserName(user.getUserName()))
            return error(response, "Username already exists or invalid", HttpStatus.CONFLICT);

        String emailRegex = "^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$";
        if (user.getEmail() == null || !user.getEmail().matches(emailRegex))
            return error(response, "Invalid email", HttpStatus.BAD_REQUEST);

        if (userRepository.existsByEmail(user.getEmail()))
            return error(response, "Email already exists", HttpStatus.CONFLICT);

        String phoneRegex = "^[0-9]{10}$";
        if (user.getPhoneNumber() == null || !user.getPhoneNumber().matches(phoneRegex))
            return error(response, "Invalid phone number", HttpStatus.BAD_REQUEST);

        if (userRepository.existsByPhoneNumber(user.getPhoneNumber()))
            return error(response, "Phone already exists", HttpStatus.CONFLICT);

        if (user.getPassword() == null || user.getPassword().length() < 7)
            return error(response, "Invalid password", HttpStatus.BAD_REQUEST);

        List<String> roles = List.of("super_admin", "admin", "customer", "seller", "delivery", "support", "manager",
                "finance", "guest");
        if (user.getRole() == null || !roles.contains(user.getRole()))
            return error(response, "Invalid role", HttpStatus.BAD_REQUEST);

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        UserEntity saved = userRepository.save(user);

        response.put("status", 201);
        response.put("message", "User created successfully");
        response.put("data", saved);
        return response;
    }

    // GET ALL
    public List<UserEntity> getAllUsers() {
        return userRepository.findAll();
    }

    // GET BY ID
    public UserEntity getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public Map<String, Object> updateUser(Long id, UserEntity userDetails) {

        Map<String, Object> response = new HashMap<>();

        UserEntity user = userRepository.findById(id).orElse(null);

        if (user == null)
            return error(response, "User not found", HttpStatus.NOT_FOUND);

        boolean isUpdated = false;

        // ---------- NAME ----------
        if (userDetails.getName() != null &&
                !userDetails.getName().equals(user.getName())) {
            user.setName(userDetails.getName());
            isUpdated = true;
        }

        // ---------- USERNAME ----------
        if (userDetails.getUserName() != null &&
                !userDetails.getUserName().equals(user.getUserName())) {

            if (userRepository.existsByUserName(userDetails.getUserName()))
                return error(response, "Username already exists", HttpStatus.CONFLICT);

            user.setUserName(userDetails.getUserName());
            isUpdated = true;
        }

        // ---------- EMAIL ----------
        if (userDetails.getEmail() != null &&
                !userDetails.getEmail().equals(user.getEmail())) {

            if (userRepository.existsByEmail(userDetails.getEmail()))
                return error(response, "Email already exists", HttpStatus.CONFLICT);

            user.setEmail(userDetails.getEmail());
            isUpdated = true;
        }

        // ---------- PHONE ----------
        if (userDetails.getPhoneNumber() != null &&
                !userDetails.getPhoneNumber().equals(user.getPhoneNumber())) {

            String phoneRegex = "^[0-9]{10}$";

            if (!userDetails.getPhoneNumber().matches(phoneRegex))
                return error(response, "Phone number must be 10 digits", HttpStatus.BAD_REQUEST);

            if (userRepository.existsByPhoneNumber(userDetails.getPhoneNumber()))
                return error(response, "Phone already exists", HttpStatus.CONFLICT);

            user.setPhoneNumber(userDetails.getPhoneNumber());
            isUpdated = true;
        }

        // ---------- STATUS ----------
        if (userDetails.getStatus() != null &&
                !userDetails.getStatus().equalsIgnoreCase(user.getStatus())) {

            String newStatus = userDetails.getStatus().toUpperCase();

            if (!newStatus.equals("ACTIVE") && !newStatus.equals("INACTIVE"))
                return error(response, "Status must be ACTIVE or INACTIVE", HttpStatus.BAD_REQUEST);

            user.setStatus(newStatus);
            isUpdated = true;
        }

        // ---------- NOTHING UPDATED ----------
        if (!isUpdated) {
            response.put("status", 200);
            response.put("message", "Nothing is updated");
            return response;
        }

        UserEntity updated = userRepository.save(user);

        response.put("status", 200);
        response.put("message", "User updated successfully");
        response.put("data", updated);

        return response;
    }

    // DELETE
    public Map<String, Object> deleteUser(Long id) {
        Map<String, Object> response = new HashMap<>();

        UserEntity user = getUserById(id);

        if (user == null)
            return error(response, "User not found", HttpStatus.NOT_FOUND);

        if (user.getDeletedAt() != null)
            return error(response, "User already deleted", HttpStatus.BAD_REQUEST);

        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);

        response.put("status", 200);
        response.put("message", "User deleted successfully");
        return response;
    }

    private Map<String, Object> error(Map<String, Object> res, String msg, HttpStatus status) {
        res.put("status", status.value());
        res.put("message", msg);
        return res;
    }
}
