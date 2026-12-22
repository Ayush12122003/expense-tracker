package com.ayush.expensetracker.dto;

public record AuthResponse(String token, String name, String email, String role) {}
