package com.taskmanager.api.user;

import com.taskmanager.api.common.BaseDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class UserDTO extends BaseDTO {

    private Long userId;
    private String loginId;
    private String password;
    private String userName;
    private String email;
    private String role;
    private String useYn;
}
