package com.campusmind.controller;

import jakarta.validation.constraints.*;

public class RegisterForm {
    @NotBlank(message = "Enter your name.") @Size(max = 80, message = "Use 80 characters or fewer.")
    private String name;
    @NotBlank(message = "Enter your email.") @Email(message = "Enter a valid email address.")
    @Size(max = 150, message = "That email is too long.")
    private String email;
    @NotNull @Size(min = 8, max = 64, message = "Use 8 to 64 characters.")
    private String password;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
