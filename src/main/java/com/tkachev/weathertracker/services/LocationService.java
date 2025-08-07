package com.tkachev.weathertracker.services;

import com.tkachev.weathertracker.dto.LocationDTO;
import com.tkachev.weathertracker.dto.UserDTO;
import com.tkachev.weathertracker.dto.WeatherResponseDTO;
import com.tkachev.weathertracker.entities.Location;
import com.tkachev.weathertracker.entities.User;
import com.tkachev.weathertracker.exceptions.LocationAlreadyExistsForUser;
import com.tkachev.weathertracker.exceptions.LocationNotFoundForUserException;
import com.tkachev.weathertracker.exceptions.UserNotFoundException;
import com.tkachev.weathertracker.repositories.LocationRepository;
import com.tkachev.weathertracker.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LocationService {

    private final LocationRepository locationRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;


    @Transactional
    public void addLocation(UserDTO userDTO, WeatherResponseDTO weatherResponseDTO) {
        Optional<User> user = userRepository.findByLogin(userDTO.getLogin());
        if (user.isEmpty()) {
            throw new UserNotFoundException();
        }
        LocationDTO locationDTO = new LocationDTO();
        locationDTO.setName(weatherResponseDTO.getName());
        locationDTO.setLatitude(weatherResponseDTO.getCoord().getLat());
        locationDTO.setLongitude(weatherResponseDTO.getCoord().getLon());
        locationDTO.setUser(user.get());
        if (user.get().getLocations().contains(fromDTOToModel(locationDTO))) {
            throw new LocationAlreadyExistsForUser();
        }
        locationRepository.save(fromDTOToModel(locationDTO));
    }

    public List<LocationDTO> getAllLocations(UserDTO userDTO) {
        List<Location> locations = locationRepository.findAllByUserLogin(userDTO.getLogin());
        return locations.stream()
                .map(location -> modelMapper.map(location, LocationDTO.class))
                .toList();
    }

    private Location fromDTOToModel(LocationDTO dto) {
        return modelMapper.map(dto, Location.class);
    }

    @Transactional
    public void deleteLocation(UserDTO userDTO, LocationDTO locationDTO) {
        Optional<User> user = userRepository.findByLogin(userDTO.getLogin());
        if (user.isEmpty()) {
            throw new UserNotFoundException();
        }
        Optional<Location> locationOpt = locationRepository.findByNameAndUser(locationDTO.getName(), user.get());
        if (locationOpt.isEmpty()) {
            throw new LocationNotFoundForUserException();
        }
        Location location = locationOpt.get();
        locationRepository.delete(location);
    }
}
