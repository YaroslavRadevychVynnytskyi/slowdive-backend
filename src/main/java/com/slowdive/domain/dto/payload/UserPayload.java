package com.slowdive.domain.dto.payload;

import com.slowdive.domain.enums.Role;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@EqualsAndHashCode(of = "id")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPayload {
    private UUID id;
    private String username;
    private String email;
    private Role role;
}
