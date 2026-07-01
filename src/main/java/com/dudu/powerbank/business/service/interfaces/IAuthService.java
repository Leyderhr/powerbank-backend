package com.dudu.powerbank.business.service.interfaces;

import com.dudu.powerbank.business.persistence.entity.UserEntity;
import com.dudu.powerbank.business.presentation.dto.LoginDTO;

public interface IAuthService {

    LoginDTO.LoginResponseDTO login(LoginDTO.LoginRequestDTO loginDTO);

    void logout();

    void processForgotPassword(String email);

    void resetPassword(String token, String newPassword);

    void changePassword(String username, String currentPassword, String newPassword);

    void activateAccount(String token);

    String createActivationToken(UserEntity user);
}
