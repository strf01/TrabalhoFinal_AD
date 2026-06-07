package pt.ipcb.ad.frontend_service.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FrontendController {

    // --- PÁGINAS PRINCIPAIS ---
    @GetMapping({"/", "/login"})
    public String login() { return "login"; }

    @GetMapping("/home")
    public String home() { return "home"; }

    @GetMapping("/atividade")
    public String atividade() { return "atividade"; }

    @GetMapping("/perfil")
    public String perfil() { return "perfil"; }

    // --- SUB-PÁGINAS (PERFIL) ---
    @GetMapping("/perfil/editar")
    public String perfilEditar() { return "sub_editar"; } // Editar Dados

    @GetMapping("/perfil/seguranca")
    public String perfilSeguranca() { return "sub_seguranca"; } // Mudar Password

    @GetMapping("/perfil/definicoes")
    public String perfilDefinicoes() { return "sub_definicoes"; } // Preferências

    @GetMapping("/perfil/garagem")
    public String perfilGaragem() { return "sub_garagem"; } // Preferências

    @GetMapping("/perfil/veiculo")
    public String perfilVeiculo() { return "sub_veiculo"; }

    @GetMapping("/atividade/transacoes")
    public String paginaTransacoes() { return "sub_transacoes"; }

    @GetMapping("/perfil/admin")
    public String perfilAdmin() { return "admin"; } // Preferências
}