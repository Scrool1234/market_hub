package com.example.market_hub.user.mapper;

import com.example.market_hub.user.dto.UserResponse;
import com.example.market_hub.user.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toUserResponse(User user);
}
