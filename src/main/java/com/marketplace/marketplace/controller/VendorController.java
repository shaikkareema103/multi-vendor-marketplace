package com.marketplace.marketplace.controller;
import com.marketplace.marketplace.dto.VendorApplyRequest;
import com.marketplace.marketplace.dto.VendorResponse;
import com.marketplace.marketplace.service.VendorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.marketplace.marketplace.dto.UserResponse;


@RestController
@RequestMapping("/api")
public class VendorController {

    @Autowired
    private VendorService vendorService;

    // Buyer applies to become vendor
    @PostMapping("/vendors/apply")
    public ResponseEntity<VendorResponse> apply(
            @Valid @RequestBody VendorApplyRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(
                vendorService.applyForVendor(request, authentication.getName()));
    }

    // Public vendor profile
    @GetMapping("/vendors/{id}")
    public ResponseEntity<VendorResponse> getVendor(@PathVariable Long id) {
        return ResponseEntity.ok(vendorService.getVendorById(id));
    }

    // Admin - list all vendors
    @GetMapping("/admin/vendors")
    public ResponseEntity<List<VendorResponse>> getAllVendors(
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(vendorService.getAllVendors(status));
    }

    // Admin - approve or reject vendor
    @PutMapping("/admin/vendors/{id}/status")
    public ResponseEntity<VendorResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(vendorService.updateVendorStatus(id, status));
    }
}