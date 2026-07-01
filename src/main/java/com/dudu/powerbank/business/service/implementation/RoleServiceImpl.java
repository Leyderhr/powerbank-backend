package com.dudu.powerbank.business.service.implementation;


import com.dudu.powerbank.business.persistence.entity.Role;
import com.dudu.powerbank.business.persistence.entity.RoleEntity;
import com.dudu.powerbank.business.persistence.repository.IRoleRepository;
import com.dudu.powerbank.business.presentation.dto.RoleDTO;
import com.dudu.powerbank.business.service.interfaces.IRoleService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RoleServiceImpl implements IRoleService {

    @Autowired
    private IRoleRepository roleRepository;

    private final ModelMapper modelMapper = new ModelMapper();

    @Override
    public RoleDTO.RoleResponseDTO saveRole(RoleDTO.RoleCreateDTO roleDTO) {

        try {
            RoleEntity savedRole = modelMapper.map(roleDTO, RoleEntity.class);
            savedRole.setName(roleDTO.getName());
            roleRepository.save(savedRole);
            return modelMapper.map(savedRole, RoleDTO.RoleResponseDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Error saving role" + e.getMessage());
        }
    }

    @Override
    public RoleDTO.RoleResponseDTO updateRole(RoleDTO.RoleCreateDTO roleDTO, Long id) {

        if (!roleRepository.existsById(id))
            throw new RuntimeException("Role not found");

        try {
            RoleEntity savedRole = modelMapper.map(roleDTO, RoleEntity.class);
            savedRole.setId(id);
            roleRepository.save(savedRole);
            return modelMapper.map(savedRole, RoleDTO.RoleResponseDTO.class);

        } catch (Exception e) {
            throw new IllegalArgumentException("Error updating role" + e.getMessage());
        }
    }

    @Override
    public List<RoleDTO.RoleResponseDTO> findAllRoles() {

        try {
            return roleRepository.findAll()
                    .stream()
                    .map(roleEntity -> modelMapper.map(roleEntity, RoleDTO.RoleResponseDTO.class))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Error finding all roles" + e.getMessage());
        }
    }

    @Override
    public RoleDTO.RoleResponseDTO findRoleById(Long id) {

        RoleEntity role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found with ID: " + id));

        return modelMapper.map(role, RoleDTO.RoleResponseDTO.class);
    }

    @Override
    public List<RoleDTO.RoleResponseDTO> findAllByOrderByIdAsc() {

        try {
            return roleRepository.findAllByOrderByIdAsc()
                    .stream()
                    .map(roleEntity -> modelMapper.map(roleEntity, RoleDTO.RoleResponseDTO.class))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Error finding all users" + e.getMessage());
        }
    }

    @Override
    public RoleDTO.RoleResponseDTO findByName(String roleName) {

        RoleEntity role = roleRepository.findByName(Role.valueOf(roleName))
                .orElseThrow(() -> new RuntimeException("Role not found with Username: " + roleName));

        return modelMapper.map(role, RoleDTO.RoleResponseDTO.class);
    }

    @Override
    public String deleteRole(Long id) {

        if (!roleRepository.existsById(id))
            throw new RuntimeException("Role not found with ID: " + id);

        roleRepository.deleteById(id);
        return "Role deleted";
    }

}
