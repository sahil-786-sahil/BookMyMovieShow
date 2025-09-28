package com.bms.BookMyShow.Service;

import com.bms.BookMyShow.Entity.User;
import com.bms.BookMyShow.dto.UserDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.bms.BookMyShow.repository.UserRepository;
import com.bms.BookMyShow.Exception.ResourseNotFoundException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    private UserDto createUser(UserDto userDto){
        User user=mapToEntity(userDto);
        User savedUser=userRepository.save(user);
        return mapToDto(savedUser);
    }

    public UserDto getUserById(Long Id){
        User user=userRepository.findById(Id)
                .orElseThrow(()->new ResourseNotFoundException("User Not Found with id:"+Id));
        return mapToDto(user);
    }

    private List<UserDto> getAllUsers(){
        List<User> users=userRepository.findAll();
        return users.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private UserDto UpdateUser(Long userId,UserDto userDto){
        User user=userRepository.findById(userId)
                .orElseThrow(()->new ResourseNotFoundException("User not Found"));
        user.setId(userDto.getId());
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        user.setPhoneNumber(userDto.getPhoneNumber());
        return mapToDto(user);
    }

    private void deleteUser(Long userId){
        User user=userRepository.findById(userId)
                .orElseThrow(()->new ResourseNotFoundException("User not found"));
        userRepository.delete(user);
    }
    private User mapToEntity(UserDto userDto){
        User user=new User();
        user.setId(userDto.getId());
        user.setName(userDto.getName());
        user.setPhoneNumber(userDto.getPhoneNumber());
        user.setEmail(userDto.getEmail());
        return user;
    }

    private UserDto mapToDto(User user){
        UserDto userDto=new UserDto();
        userDto.setId(user.getId());
        userDto.setName(user.getName());
        userDto.setPhoneNumber(user.getPhoneNumber());
        userDto.setEmail(userDto.getEmail());
        return userDto;
    }
}
