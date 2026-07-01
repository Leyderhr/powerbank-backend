package com.dudu.powerbank.business.service.implementation;

import com.dudu.powerbank.business.persistence.entity.Role;
import com.dudu.powerbank.business.persistence.entity.RoleEntity;
import com.dudu.powerbank.business.persistence.entity.UserEntity;
import com.dudu.powerbank.business.persistence.entity.UserType;
import com.dudu.powerbank.business.persistence.repository.IRoleRepository;
import com.dudu.powerbank.business.persistence.repository.IUserRepository;
import com.dudu.powerbank.business.presentation.dto.UserDTO;
import com.dudu.powerbank.business.service.interfaces.IUserService;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class UserServiceImpl implements IUserService {


    private final IUserRepository userRepository;

    private final IRoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthServiceImpl authService;

    private final ModelMapper modelMapper = new ModelMapper();

    @Override
    public UserDTO.UserResponseDTO saveUser(UserDTO.UserCreateDTO userDTO) {


        try {
            Set<RoleEntity> roles = getOrCreateRoles(userDTO.getRoles());

            UserEntity savedUser = modelMapper.map(userDTO, UserEntity.class);
            savedUser.setPassword(passwordEncoder.encode(userDTO.getPassword()));
            savedUser.setCreatedAt(LocalDateTime.now());
            savedUser.setUserType(UserType.NEW);
            savedUser.setStatus(false); // Usuario inactivo hasta activación
            savedUser.setRoles(roles);
            userRepository.save(savedUser);

            // Crear token de activación y enviar email
            authService.createActivationToken(savedUser);
            
            return convertToUserResponseDTO(savedUser);
        } catch (Exception e) {
            throw new RuntimeException("Error saving user" + e.getMessage());
        }
    }

    @Override
    public UserDTO.UserResponseDTO updateUser(UserDTO.UserCreateDTO userDTO, Long id) {

        Optional<UserEntity> recuperedUserd;

        if (!userRepository.existsById(id))
            throw new RuntimeException("User not found");
        else
            recuperedUserd = userRepository.findById(id);

        try {
            UserEntity savedUser = modelMapper.map(userDTO, UserEntity.class);
            savedUser.setId(id);

            if(recuperedUserd.isPresent()){
                savedUser.setAccountBalance(recuperedUserd.get().getAccountBalance());
                savedUser.setCreatedAt(recuperedUserd.get().getCreatedAt());
                savedUser.setLastRentalDate(recuperedUserd.get().getLastRentalDate());
                savedUser.setTotalRentals(recuperedUserd.get().getTotalRentals());
                savedUser.setUserType(recuperedUserd.get().getUserType());
                savedUser.setRents(recuperedUserd.get().getRents());

            }

            // Actualizar roles si vienen en el DTO
            if (userDTO.getRoles() != null && !userDTO.getRoles().isEmpty()) {
                Set<RoleEntity> roles = getOrCreateRoles(userDTO.getRoles());
                savedUser.setRoles(roles);
            }

            userRepository.save(savedUser);
            return convertToUserResponseDTO(savedUser);

        } catch (Exception e) {
            throw new IllegalArgumentException("Error updating user" + e.getMessage());
        }
    }

    @Override
    public UserDTO.UserResponseDTO updateUserAccountBalance(Float accountBalance, Long id) {

        if (!userRepository.existsById(id))
            throw new RuntimeException("User not found");

        try {
            UserEntity updatedUser = userRepository.getReferenceById(id);
            updatedUser.setAccountBalance(updatedUser.getAccountBalance() + accountBalance);
            userRepository.save(updatedUser);
            return convertToUserResponseDTO(updatedUser);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error updating account balance user" + e.getMessage());
        }
    }

    @Override
    public String deleteUser(Long id) {

        if (!userRepository.existsById(id))
            throw new RuntimeException("User not found with ID: " + id);

        userRepository.deleteById(id);
        return "User deleted";
    }

    @Override
    public List<UserDTO.UserResponseDTO> findAllUsers() {
        try {
            return userRepository.findAll()
                    .stream()
                    .map(this::convertToUserResponseDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Error finding all users: " + e.getMessage());
        }
    }

    @Override
    public List<UserDTO.UserResponseDTO> findAllByOrderByIdAsc() {
        try {
            return userRepository.findAllByOrderByIdAsc()
                    .stream()
                    .map(this::convertToUserResponseDTO)
                    .toList();

        } catch (Exception e) {
            throw new RuntimeException("Error finding all users: " + e.getMessage());
        }
    }

    @Override
    public UserDTO.UserResponseDTO findUserById(Long id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + id));

        return convertToUserResponseDTO(user);
    }


    @Override
    public UserDTO.UserResponseDTO findUserByUsername(String username) {

        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with Username: " + username));

        return convertToUserResponseDTO(user);
    }


    // Metodo auxiliar para convertir UserEntity a UserResponseDTO
    //=================================================================================================================
    private UserDTO.UserResponseDTO convertToUserResponseDTO(UserEntity userEntity) {
        UserDTO.UserResponseDTO responseDTO = modelMapper.map(userEntity, UserDTO.UserResponseDTO.class);

        // Convertir Set<RoleEntity> a Set<String>
        if (userEntity.getRoles() != null) {
            Set<String> roleNames = userEntity.getRoles().stream()
                    .map(roleEntity -> roleEntity.getName().toString())
                    .collect(Collectors.toSet());
            responseDTO.setRoles(roleNames);
        }

        return responseDTO;
    }


    // Metodo auxiliar para obtener o crear roles
    private Set<RoleEntity> getOrCreateRoles(Set<String> roleNames) {
        return roleNames.stream()
                .map(roleName -> {
                    try {
                        Role roleEnum = Role.valueOf(roleName);
                        // Buscar el rol existente
                        return roleRepository.findByName(roleEnum)
                                .orElseGet(() -> {
                                    // Si no existe, crearlo (esto debería ser raro)
                                    RoleEntity newRole = RoleEntity.builder()
                                            .name(roleEnum)
                                            .build();
                                    return roleRepository.save(newRole);
                                });
                    } catch (IllegalArgumentException e) {
                        throw new RuntimeException("Invalid role name: " + roleName);
                    }
                })
                .collect(Collectors.toSet());
    }

}
