package com.marketplace.marketplace.service;
import com.marketplace.marketplace.dto.UserResponse;
import com.marketplace.marketplace.dto.VendorApplyRequest;
import com.marketplace.marketplace.dto.VendorResponse;
import com.marketplace.marketplace.model.User;
import com.marketplace.marketplace.model.VendorProfile;
import com.marketplace.marketplace.repository.UserRepository;
import com.marketplace.marketplace.repository.VendorProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;




@Service
public class VendorService {

    @Autowired
    private VendorProfileRepository vendorProfileRepository;

    @Autowired
    private UserRepository userRepository;

    public VendorResponse applyForVendor(VendorApplyRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (vendorProfileRepository.existsByUserId(user.getId())) {
            throw new RuntimeException("Vendor profile already exists");
        }

        VendorProfile vendor = new VendorProfile();
        vendor.setUser(user);
        vendor.setShopName(request.getShopName());
        vendor.setDescription(request.getDescription());
        vendor.setContactDetails(request.getContactDetails());
        vendor.setStatus(VendorProfile.VendorStatus.PENDING);

        vendorProfileRepository.save(vendor);
        return mapToResponse(vendor);
    }

    public VendorResponse getVendorById(Long id) {
        VendorProfile vendor = vendorProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendor not found"));
        return mapToResponse(vendor);
    }

    public List<VendorResponse> getAllVendors(String status) {
        List<VendorProfile> vendors;
        if (status != null) {
            vendors = vendorProfileRepository.findAll().stream()
                    .filter(v -> v.getStatus().name().equalsIgnoreCase(status))
                    .collect(Collectors.toList());
        } else {
            vendors = vendorProfileRepository.findAll();
        }
        return vendors.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public VendorResponse updateVendorStatus(Long id, String status) {
        VendorProfile vendor = vendorProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendor not found"));
        vendor.setStatus(VendorProfile.VendorStatus.valueOf(status.toUpperCase()));
        vendorProfileRepository.save(vendor);
        return mapToResponse(vendor);
    }

    private VendorResponse mapToResponse(VendorProfile vendor) {
        VendorResponse response = new VendorResponse();
        response.setId(vendor.getId());
        response.setUserId(vendor.getUser().getId());
        response.setShopName(vendor.getShopName());
        response.setDescription(vendor.getDescription());
        response.setContactDetails(vendor.getContactDetails());
        response.setStatus(vendor.getStatus().name());
        response.setRating(vendor.getRating());
        response.setEmail(vendor.getUser().getEmail());
        response.setName(vendor.getUser().getName());
        return response;
    }
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> {
                    UserResponse response = new UserResponse();
                    response.setId(user.getId());
                    response.setName(user.getName());
                    response.setEmail(user.getEmail());
                    response.setRole(user.getRole().name());
                    response.setStatus(user.getStatus().name());
                    response.setCreatedAt(user.getCreatedAt());
                    return response;
                }).collect(Collectors.toList());
    }
}