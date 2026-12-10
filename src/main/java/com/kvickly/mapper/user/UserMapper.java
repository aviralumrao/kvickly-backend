package com.kvickly.mapper.user;

import com.kvickly.dto.user.MeResponseDto;
import com.kvickly.entity.user.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public MeResponseDto toMeResponse(User user) {
        return new MeResponseDto(user.getPhone(), user.getName(), user.getRole(), user.getStatus());
    }
}
