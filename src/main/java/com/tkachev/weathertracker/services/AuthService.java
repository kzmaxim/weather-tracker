package com.tkachev.weathertracker.services;


import com.tkachev.weathertracker.dto.UserDTO;
import com.tkachev.weathertracker.entities.Session;
import com.tkachev.weathertracker.entities.User;
import com.tkachev.weathertracker.exceptions.UserNotFoundException;
import com.tkachev.weathertracker.repositories.LocationRepository;
import com.tkachev.weathertracker.repositories.SessionRepository;
import com.tkachev.weathertracker.repositories.UserRepository;
import com.tkachev.weathertracker.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final SessionRepository sessionRepository;


    public Optional<UserDTO> findByLoginAndPassword(String login, String rawPassword) {
        Optional<User> user = userRepository.findByLogin(login);

        if (user.isPresent() && PasswordUtil.matches(rawPassword, user.get().getPassword())) {
            return Optional.of(fromModelToDTO(user.get()));
        }
        throw new UserNotFoundException();
    }


    public Optional<UserDTO> findByLogin(String login) {
        Optional<User> userOpt = userRepository.findByLogin(login);
        if (userOpt.isPresent()) {
            return Optional.of(fromModelToDTO(userOpt.get()));
        }
        return Optional.empty();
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
        Optional<User> userOpt = userRepository.findByLogin(dto.getLogin());
        if (userOpt.isEmpty()) {
            return null;
        }
        User user = modelMapper.map(userOpt.get(), User.class);
        if (user.getLocations() == null) {
            user.setLocations(new ArrayList<>());
        }
        if (user.getSessions() == null) {
            user.setSessions(new ArrayList<>());
        }
        checkSession(user);
        List<Session> sessions = sessionRepository.findAllByUser(user);
        if (sessions.isEmpty()) {
            Session session = new Session();
            session.setId(UUID.randomUUID());
            session.setExpiresAt(LocalDateTime.now().plusHours(10));
            user.addSession(session);
            sessionRepository.save(session);
        }
        return user;
    }

    private void checkSession(User user) {
        if (user.getSessions() == null || user.getSessions().isEmpty()) {
            return;
        }
        for(Session session : user.getSessions()) {
            if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
                sessionRepository.delete(session);
            }
        }
    }

    @Transactional
    public User createUserWithSession(UserDTO userDTO) {
        userDTO.setPassword(PasswordUtil.hash(userDTO.getPassword()));
        User user = modelMapper.map(userDTO, User.class);
        if (user.getLocations() == null) user.setLocations(new ArrayList<>());
        if (user.getSessions() == null) user.setSessions(new ArrayList<>());
        User savedUser = userRepository.save(user);

        Session session = new Session();
        session.setId(UUID.randomUUID());
        session.setExpiresAt(LocalDateTime.now().plusHours(10));
        session.setUser(savedUser);
        sessionRepository.save(session);

        savedUser.getSessions().add(session);

        return savedUser;
    }

    @Transactional
    public User setSessionForUser(UserDTO userDTO) {
        return fromDTOToModel(userDTO);
    }

    @Transactional
    public void deleteSession(UserDTO userDTO) {
        Optional<User> userOpt = userRepository.findByLogin(userDTO.getLogin());
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            List<Session> sessions = sessionRepository.findAllByUser(user);
            sessionRepository.deleteAll(sessions);
            user.getSessions().clear();
            return;
        }
        throw new UserNotFoundException();
    }

}
