package requestCollection.address.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import requestCollection.address.dto.AddressRequestDTO;
import requestCollection.address.dto.AddressResponseDTO;
import requestCollection.address.entity.Address;
import requestCollection.address.repository.AddressRepository;
import requestCollection.user.entity.User;
import requestCollection.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressService(AddressRepository addressRepository, UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    private User getUserById(UUID userId) {
        return this.userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
    }



    private Address getAddressOwnedBy(UUID id, UUID userId) {
        Address address = this.addressRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Endereço não encontrado."));
        if (!address.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não tem permissão para acessar este endereço.");
        }
        return address;
    }

    public void createdAddress(UUID userId, AddressRequestDTO data) {
        Address address = new Address(data.cep(), data.city(), data.number(), getUserById(userId));
        this.addressRepository.save(address);
    }

    public Page<AddressResponseDTO> getAllAddress(int page, int size, UUID userId) {
        int safePage = Math.max(0, page);
        int safeSize = Math.clamp(size, 1, 100);
        Pageable pageable = PageRequest.of(safePage, safeSize);
        Page<Address> addresses = this.addressRepository.findByUserId(userId, pageable);
        return addresses.map(AddressResponseDTO::new);
    }

    public AddressResponseDTO updateAddress(UUID id, UUID userId, AddressRequestDTO data) {
        Address address = getAddressOwnedBy(id, userId);
        address.setCep(data.cep());
        address.setCity(data.city());
        address.setNumber(data.number());
        this.addressRepository.save(address);
        return new AddressResponseDTO(address);
    }

    public void deleteAddress(UUID id, UUID userId) {
        Address address = getAddressOwnedBy(id, userId);
        this.addressRepository.delete(address);
    }
}
