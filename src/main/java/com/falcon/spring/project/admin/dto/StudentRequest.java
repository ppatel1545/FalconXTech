package com.falcon.spring.project.admin.dto;

import com.falcon.spring.project.admin.enums.EnrollmentStatus;
import com.falcon.spring.project.util.AppConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record StudentRequest(
        @NotBlank(message = "User ID is required")
        @Size(max = AppConstants.MAX_USER_ID_LENGTH, message = "User ID is too long")
        String userId,

        @Size(max = AppConstants.MAX_PASSWORD_LENGTH, message = "Password is too long")
        String password,

        @NotBlank(message = "Full name is required")
        @Size(max = AppConstants.MAX_NAME_LENGTH, message = "Full name is too long")
        String fullName,

        @NotNull(message = "Date of birth is required")
        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth,

        @NotBlank(message = "Gender is required")
        @Size(max = 20, message = "Gender is too long")
        String gender,

        @NotBlank(message = "Contact number is required")
        @Pattern(regexp = "^[0-9+\\-() ]{7,15}$", message = "Contact number is invalid")
        String contactNumber,

        @Size(max = 15, message = "Parent contact number is too long")
        @Pattern(regexp = "^[0-9+\\-() ]{0,15}$", message = "Parent contact number is invalid")
        String parentContactNumber,

        @NotBlank(message = "Address is required")
        @Size(max = AppConstants.MAX_ADDRESS_LENGTH, message = "Address is too long")
        String address,

        @NotNull(message = "Enrollment status is required")
        EnrollmentStatus enrollmentStatus
) {
}
