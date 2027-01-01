package requestCollection.address.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import requestCollection.address.dto.AddressRequestDTO;
import requestCollection.address.dto.AddressResponseDTO;
import requestCollection.address.service.AddressService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import requestCollection.user.entity.User;

import java.util.UUID;

@RestController
@RequestMapping("/address")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @PostMapping
    public ResponseEntity<Void> create(@RequestBody @Valid AddressRequestDTO data, @AuthenticationPrincipal User user){
        UUID userId = user.getId();
        this.addressService.createdAddress(userId, data);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping
    public ResponseEntity<Page<AddressResponseDTO>> getAll(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User user
            ){
        UUID userId = user.getId();
        return ResponseEntity.ok(this.addressService.getAllAddress(page, size, userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AddressResponseDTO> update(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user,
            @RequestBody @Valid AddressRequestDTO data) {
        return ResponseEntity.ok(this.addressService.updateAddress(id, user.getId(), data));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal User user){
        UUID userId = user.getId();
        this.addressService.deleteAddress(id, userId);
        return ResponseEntity.noContent().build();
    }
}
