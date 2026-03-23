package com.bolto.bolto.config; // Sugestão de pacote

import com.bolto.bolto.domain.usuario.PerfisUsuario;
import com.bolto.bolto.domain.usuario.Usuario;

import com.bolto.bolto.repositories.UsuarioRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@Slf4j // Usando um logger
public class InitAdminConfig {

    // Injetando as dependências necessárias via construtor
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder; // Usando a interface, como em nossos services

    // As credenciais do SUPER_ADMIN virão do application.properties
    @Value("${application.admin.name}")
    private String adminName;
    @Value("${application.admin.email}")
    private String adminEmail;
    @Value("${application.admin.password}")
    private String adminPassword;

    @Bean
    @Transactional // Envolvendo a operação em uma transação para garantir consistência
    public CommandLineRunner initDatabase() {
        return args -> {
            // Verifica se já existe algum usuário no banco
            if (usuarioRepository.count() == 0) {
                log.info("Nenhum usuário encontrado. Criando usuário SUPER_ADMIN...");

                // 2. Criar e salvar a entidade Usuario associada
                Usuario superAdmin = new Usuario();
                superAdmin.setNome(adminName);
                superAdmin.setEmail(adminEmail);
                superAdmin.setSenha(passwordEncoder.encode(adminPassword));
                superAdmin.setPerfilUsuario(PerfisUsuario.SUPER_ADMIN); // Perfil correto
                superAdmin.setIsAtivo(true);
                superAdmin.setIsVerificado(true);
                
                usuarioRepository.save(superAdmin);
                log.info("Usuário SUPER_ADMIN criado com sucesso! Email: {}", adminEmail);
            } else {
                log.info("O banco de dados já contém usuários. Nenhuma ação foi necessária.");
            }
        };
    }
}