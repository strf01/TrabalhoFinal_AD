package pt.ipcb.ad.auth_service.dtos;

import lombok.Data;

@Data
public class UserPasswordDTO {
    private String currentPassword;
    private String newPassword;
}