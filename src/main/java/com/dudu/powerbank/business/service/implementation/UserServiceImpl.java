package com.dudu.powerbank.business.service.implementation;

import com.dudu.powerbank.business.exception.ResourceNotFoundException;
import com.dudu.powerbank.business.persistence.entity.Role;
import com.dudu.powerbank.business.persistence.entity.RoleEntity;
import com.dudu.powerbank.business.persistence.entity.UserEntity;
import com.dudu.powerbank.business.persistence.entity.UserType;
import com.dudu.powerbank.business.persistence.repository.IRoleRepository;
import com.dudu.powerbank.business.persistence.repository.IUserRepository;
import com.dudu.powerbank.business.presentation.dto.UserDTO;
import com.dudu.powerbank.business.service.interfaces.IUserService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {

    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthServiceImpl authService;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public UserDTO.UserResponseDTO saveUser(UserDTO.UserCreateDTO userDTO) {
        Set<RoleEntity> roles = getOrCreateRoles(userDTO.getRoles());

        UserEntity savedUser = modelMapper.map(userDTO, UserEntity.class);
        savedUser.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        savedUser.setCreatedAt(LocalDateTime.now());
        savedUser.setUserType(UserType.NEW);
        savedUser.setStatus(false);
        savedUser.setRoles(roles);
        userRepository.save(savedUser);

        authService.createActivationToken(savedUser);
        return convertToUserResponseDTO(savedUser);
    }

    @Override
    @Transactional
    public UserDTO.UserResponseDTO updateUser(UserDTO.UserCreateDTO userDTO, Long id) {
        UserEntity existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Copiar solo campos editables (no password? mejor manejarlo aparte)
        existingUser.setUsername(userDTO.getUsername());
        existingUser.setEmail(userDTO.getEmail());
        if (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        }
        if (userDTO.getRoles() != null && !userDTO.getRoles().isEmpty()) {
            existingUser.setRoles(getOrCreateRoles(userDTO.getRoles()));
        }
        userRepository.save(existingUser);
        return convertToUserResponseDTO(existingUser);
    }

    @Override
    @Transactional
    public UserDTO.UserResponseDTO updateUserAccountBalance(Float accountBalance, Long id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setAccountBalance(user.getAccountBalance() + accountBalance);
        userRepository.save(user);
        return convertToUserResponseDTO(user);
    }

    @Override
    public String deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with ID: " + id);
        }
        userRepository.deleteById(id);
        return "User deleted";
    }

    @Override
    public List<UserDTO.UserResponseDTO> findAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToUserResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDTO.UserResponseDTO> findAllByOrderByIdAsc() {
        return userRepository.findAllByOrderByIdAsc().stream()
                .map(this::convertToUserResponseDTO)
                .toList();
    }

    @Override
    public UserDTO.UserResponseDTO findUserById(Long id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        return convertToUserResponseDTO(user);
    }

    @Override
    public UserDTO.UserResponseDTO findUserByUsername(String username) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with Username: " + username));
        return convertToUserResponseDTO(user);
    }

    // ========== PRIVATE HELPERS ==========

    private UserDTO.UserResponseDTO convertToUserResponseDTO(UserEntity userEntity) {
        UserDTO.UserResponseDTO responseDTO = modelMapper.map(userEntity, UserDTO.UserResponseDTO.class);
        if (userEntity.getRoles() != null) {
            Set<String> roleNames = userEntity.getRoles().stream()
                    .map(role -> role.getName().toString())
                    .collect(Collectors.toSet());
            responseDTO.setRoles(roleNames);
        }
        return responseDTO;
    }

    private Set<RoleEntity> getOrCreateRoles(Set<String> roleNames) {
        return roleNames.stream()
                .map(roleName -> {
                    try {
                        Role roleEnum = Role.valueOf(roleName);
                        return roleRepository.findByName(roleEnum)
                                .orElseGet(() -> roleRepository.save(RoleEntity.builder().name(roleEnum).build()));
                    } catch (IllegalArgumentException e) {
                        throw new RuntimeException("Invalid role name: " + roleName);
                    }
                })
                .collect(Collectors.toSet());
    }
}