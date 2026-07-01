package com.dudu.powerbank.business.service.interfaces;

import com.dudu.powerbank.business.presentation.dto.UserDTO.*;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IUserService {

    UserResponseDTO saveUser(UserCreateDTO userDTO);

    UserResponseDTO updateUser(UserCreateDTO userDTO, Long id);

    UserResponseDTO updateUserAccountBalance(Float accountBalance, Long id);

    List<UserResponseDTO> findAllUsers();

    UserResponseDTO findUserById(Long id);

    List<UserResponseDTO> findAllByOrderByIdAsc();

    UserResponseDTO findUserByUsername(String username);

    String deleteUser(Long id);

}
