package com.jpmc.midascore.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;

import com.jpmc.midascore.repository.UserRepository;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Balance; // ✅ Use the provided Balance class

@RestController
@RequestMapping(produces = MediaType.APPLICATION_JSON_VALUE)
public class BalanceController {

    private final UserRepository userRepository;

    public BalanceController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ✅ Expose GET /balance?userId=123
    @GetMapping("/balance")
    public Balance getUserBalance(@RequestParam("userId") Long userId) {
        UserRecord user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            // User not found → return 0 balance
            return new Balance(0.0f);
        }
        // Return actual balance
        return new Balance(user.getBalance());
    }
}
