package com.affiliatelink.profile.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAdvertiserReq(
        @NotBlank(message = "email must not be blank")
        @Email(message = "try an valid email")
        @Size(max = 255)
        String email,

        @NotBlank
        @Size(min = 8, max = 72)
        String password,


        @NotBlank(message = "company must not be blank")
        @Size(max = 200)
        String companyName,

        @NotBlank(message = "sector cant be blank")
        @Size(max = 90)
        String sector,

        @NotBlank(message = "website cant be blank")
        @Size(max = 100)
        String website

) { }

