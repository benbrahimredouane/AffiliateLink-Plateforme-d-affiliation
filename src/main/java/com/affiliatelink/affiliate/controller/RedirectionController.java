package com.affiliatelink.affiliate.controller;

import com.affiliatelink.affiliate.service.TrackingService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/r")
public class RedirectionController {
    private final TrackingService trackingService;

    @PostMapping("/{code}")
    public ResponseEntity<Object> enregistrerClic(@PathVariable("code") String code , HttpServletRequest request){
        String ipAdress = request.getRemoteAddr();
        String Urlcode = code;
        trackingService.enregisterClick(Urlcode , ipAdress);

        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();

    }
}
