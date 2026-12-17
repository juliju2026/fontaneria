package com.jcfontaneria.fontaneria.controller;

import com.jcfontaneria.fontaneria.entity.Usuario;
import com.jcfontaneria.fontaneria.service.UsuarioService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/usuarios")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "usuarios/lista-usuarios";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setActivo(true);
        model.addAttribute("usuario", nuevoUsuario);
        model.addAttribute("roles", usuarioService.listarRoles());
        return "usuarios/form-usuario";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt = usuarioService.buscarPorId(id);
        if (usuarioOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("mensaje", "Usuario no encontrado.");
            return "redirect:/usuarios";
        }
        Usuario usuario = usuarioOpt.get();
        // Evita mostrar el hash en el input de contraseña
        usuario.setPassword("");
        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", usuarioService.listarRoles());
        return "usuarios/form-usuario";
    }

    @PostMapping("/guardar")
    public String guardarUsuario(@ModelAttribute("usuario") Usuario usuario,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        Optional<Usuario> mismoUsername = usuarioService.buscarPorUsername(usuario.getUsername());
        boolean duplicado = mismoUsername.isPresent()
                && (usuario.getId() == null || !mismoUsername.get().getId().equals(usuario.getId()));

        if (duplicado) {
            model.addAttribute("error", "Ya existe un usuario con ese nombre de login.");
            model.addAttribute("roles", usuarioService.listarRoles());
            return "usuarios/form-usuario";
        }

        usuarioService.guardar(usuario);
        redirectAttributes.addFlashAttribute("mensaje", "Usuario guardado correctamente.");
        return "redirect:/usuarios";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        usuarioService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensaje", "Usuario eliminado correctamente.");
        return "redirect:/usuarios";
    }
}