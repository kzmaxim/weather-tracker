package com.tkachev.weathertracker.services;


import com.tkachev.weathertracker.dto.UserDTO;
import com.tkachev.weathertracker.entities.User;
import com.tkachev.weathertracker.repositories.LocationRepository;
import com.tkachev.weathertracker.repositories.SessionRepository;
import com.tkachev.weathertracker.repositories.UserRepository;
import com.tkachev.weathertracker.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;


    public Optional<UserDTO> findByLoginAndPassword(String login, String rawPassword) {
        Optional<User> user = userRepository.findByLogin(login);

        if (user.isPresent() && PasswordUtil.matches(rawPassword, user.get().getPassword())) {
            return Optional.of(fromModelToDTO(user.get()));
        }
        return Optional.empty();
    }


    public Optional<UserDTO> findByLogin(String login) {
        Optional<User> userOpt = userRepository.findByLogin(login);
        return userOpt.map(this::fromModelToDTO);
    }

    @Transactional
    public void createUser(UserDTO userDTO) {
        userDTO.setPassword(PasswordUtil.hash(userDTO.getPassword()));
        fromModelToDTO(userRepository.save(fromDTOToModel(userDTO)));
    }

    private UserDTO fromModelToDTO(User model) {
        return modelMapper.map(model, UserDTO.class);
    }

    private User fromDTOToModel(UserDTO dto) {
        User user = modelMapper.map(dto, User.class);
        user.setLocations(new ArrayList<>());
        user.setSessions(new ArrayList<>());
        return user;
    }

}
