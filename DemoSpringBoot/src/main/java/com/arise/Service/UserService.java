package com.arise.Service;

import com.arise.Repository.UserRepository;
import com.arise.config.JwtProvider;
import com.arise.model.Users;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtProvider jwtProvider;

    public Users findByJwtToken(String jwt) throws Exception {
        String email =jwtProvider.getEmailFromJwtToken(jwt);
        Users users = findByUserEmail(email);
        return users;
    }

    private Users findByUserEmail(String email) throws Exception {
        Users user = userRepository.findByEmail(email);
        if(user==null){
            throw new Exception("User not found..");
        }
        return user;
    }


}
