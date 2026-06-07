package pt.ipcb.ad.auth_service.dtos;

import lombok.Data;
import pt.ipcb.ad.auth_service.models.UserPreferences;
import java.util.Set;

@Data
public class UserUpdateDTO {
    private String name;
    private Set<UserPreferences> preferences;
}