package com.tms.context;

import com.tms.entity.TmsUser;
import lombok.Data;

@Data
public class CurrentUser {
    private Long id;
    private String username;
    private String role;
    private String realName;
    
    public static CurrentUser from(TmsUser user) {
        CurrentUser currentUser = new CurrentUser();
        currentUser.setId(user.getId());
        currentUser.setUsername(user.getUsername());
        currentUser.setRole(user.getRole());
        currentUser.setRealName(user.getRealName());
        return currentUser;
    }
}
