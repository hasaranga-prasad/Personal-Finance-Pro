package com.icbt.msc.PersonalFinancePro.user;
import com.icbt.msc.PersonalFinancePro.role.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepo userRepo;

    @Override
    public UserResponseDTO getAllUsers() {
        try {
            List<User> userList = userRepo.findAllUsersOrderedByCreationDate();
            if (userList.isEmpty()) {
                return buildResponse(404, "No users found", null);
            }
            List<UserListDTO> userDTOList = userList.stream()
                    .map(user -> new UserListDTO(
                            user.getId(),
                            user.fullName(),
                            user.getRoles().stream()
                                    .map(Role::getName)
                                    .collect(Collectors.joining(", ")),
                            user.getEmail()
                    ))
                    .collect(Collectors.toList());

            return buildResponse(200, "Users retrieved successfully", userDTOList);

        } catch (Exception e) {
            return buildResponse(500, "An error occurred: " + e.getMessage(), null);
        }
    }

    private UserResponseDTO buildResponse(int statusCode, String message, Object data) {
        return UserResponseDTO.builder()
                .statusCode(statusCode)
                .message(message)
                .data(data)
                .build();
    }
}
