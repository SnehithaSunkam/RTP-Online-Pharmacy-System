package com.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dao.PasswordResetTokenDao;
import com.model.PasswordResetToken;
@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/api/passwordResetToken")
public class PasswordResetTokenController {

    @Autowired
    private PasswordResetTokenDao tokenDao;

    // Save new token
    @PostMapping("/add")
    public PasswordResetToken addToken(@RequestBody PasswordResetToken token) {
        tokenDao.save(token);
        return token;
    }

    // Find token details by token string
    @GetMapping("/find")
    public PasswordResetToken findByToken(@RequestParam String token) {
        PasswordResetToken prt = tokenDao.findByToken(token);
        if (prt == null) {
            throw new RuntimeException("Token not found.");
        }
        return prt;
    }

    // Delete token by token string
    @DeleteMapping("/delete")
    public String deleteByToken(@RequestParam String token) {
        tokenDao.deleteByToken(token);
        return "Token deleted successfully";
    }
}

