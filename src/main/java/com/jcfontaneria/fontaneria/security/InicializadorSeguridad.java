package com.jcfontaneria.fontaneria.security;

import com.jcfontaneria.fontaneria.entity.Permiso;
import com.jcfontaneria.fontaneria.entity.Rol;
import com.jcfontaneria.fontaneria.entity.Usuario;
import com.jcfontaneria.fontaneria.repository.PermisoRepository;
import com.jcfontaneria.fontaneria.repository.RolRepository;
import com.jcfontaneria.fontaneria.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class InicializadorSeguridad {

    @Bean
    CommandLineRunner cargarRolesYAdmin(
            PermisoRepository permisoRepo,
            RolRepository rolRepo,
            UsuarioRepository usuarioRepo,
            PasswordEncoder encoder,
            @Value("${app.admin.username}") String adminUsername,
            @Value("${app.admin.password:}") String adminPassword) {

        return args -> {
            // 1. Permisos (authorities granulares por módulo y acción)
            Permiso clientesVer = crearPermisoSiNoExiste(permisoRepo, "CLIENTES_VER", "Ver listado y ficha de clientes");
            Permiso clientesEditar = crearPermisoSiNoExiste(permisoRepo, "CLIENTES_EDITAR", "Crear y editar clientes");

            Permiso averiasVer = crearPermisoSiNoExiste(permisoRepo, "AVERIAS_VER", "Ver servicios de avería");
            Permiso averiasEditar = crearPermisoSiNoExiste(permisoRepo, "AVERIAS_EDITAR", "Crear, editar y gestionar averías");

            Permiso categoriasVer = crearPermisoSiNoExiste(permisoRepo, "CATEGORIAS_VER", "Ver categorías de avería");
            Permiso categoriasEditar = crearPermisoSiNoExiste(permisoRepo, "CATEGORIAS_EDITAR", "Crear y editar categorías de avería");

            Permiso usuariosGestionar = crearPermisoSiNoExiste(permisoRepo, "USUARIOS_GESTIONAR", "Gestionar usuarios y roles");

            // 2. Roles con su conjunto de permisos asignado
            Rol rolAdmin = guardarRolConPermisos(
                    rolRepo,
                    "ADMINISTRADOR",
                    "Acceso total",
                    Set.of(
                            clientesVer, clientesEditar,
                            averiasVer, averiasEditar,
                            categoriasVer, categoriasEditar,
                            usuariosGestionar
                    )
            );

            guardarRolConPermisos(
                    rolRepo,
                    "COMERCIAL",
                    "Gestión de clientes, presupuestos y facturas",
                    Set.of(clientesVer, clientesEditar, averiasVer, averiasEditar, categoriasVer)
            );

            guardarRolConPermisos(
                    rolRepo,
                    "TECNICO",
                    "Gestión de averías y categorías",
                    Set.of(clientesVer, averiasVer, averiasEditar, categoriasVer, categoriasEditar)
            );

            guardarRolConPermisos(
                    rolRepo,
                    "CONSULTA",
                    "Solo lectura",
                    Set.of(clientesVer, averiasVer, categoriasVer)
            );

            // 3. Usuario administrador inicial
            if (!usuarioRepo.existsByUsername(adminUsername)) {
                if (adminPassword == null || adminPassword.length() < 6) {
                    throw new IllegalStateException(
                            "Define APP_ADMIN_PASSWORD con al menos 6 caracteres");
                }
                Usuario admin = new Usuario();
                admin.setUsername(adminUsername);
                admin.setPassword(encoder.encode(adminPassword));
                admin.setNombre("Administrador");
                admin.setApellidos("Sistema");
                admin.setActivo(true);
                admin.setRol(rolAdmin);
                usuarioRepo.save(admin);
            }
        };
    }

    private Permiso crearPermisoSiNoExiste(PermisoRepository repo, String nombre, String descripcion) {
        return repo.findByNombre(nombre).orElseGet(() -> {
            Permiso permiso = new Permiso();
            permiso.setNombre(nombre);
            permiso.setDescripcion(descripcion);
            return repo.save(permiso);
        });
    }

    private Rol guardarRolConPermisos(RolRepository repo, String nombre, String descripcion, Set<Permiso> permisos) {
        Rol rol = repo.findByNombre(nombre).orElseGet(Rol::new);
        rol.setNombre(nombre);
        rol.setDescripcion(descripcion);
        rol.setPermisos(permisos);
        return repo.save(rol);
    }
}