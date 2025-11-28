package com.example.userservices.dto;

import com.example.userservices.entities.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
@Data
@AllArgsConstructor @NoArgsConstructor
public class UserResponse {
    private String id;
    private String keycloakId;
    private String email ;
    private String firstName;
    private String lastName;
    private String password;
    private LocalDate createdAt;
    private LocalDate updatedAt;




}
