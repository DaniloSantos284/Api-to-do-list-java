package com.danilo.api_gestao_de_projetos.config;

// importações locais e do spring
import com.danilo.api_gestao_de_projetos.service.UsuarioService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import com.danilo.api_gestao_de_projetos.security.JwtUtil;

import java.io.IOException;

// OncePerRequestFilter faz o "filtro" rodar uma vez por requisição / @Component declara que será gerenciado do spring
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // Utilitário para manipulação de tokens JWT
    private final JwtUtil jwtUtil;

    // Necessário para Serviços de operações com o usuário
    private final UsuarioService usuarioService;

    // Contrutor - Recebe as dependências por injeção (O spring mesmo irá fornecer)
    public JwtAuthenticationFilter (JwtUtil jwtUtil, UsuarioService usuarioService) {
        this.jwtUtil = jwtUtil;
        this.usuarioService = usuarioService;
    }

    /*
        - Metodo obrigatório ao extender de OncePerRequestFilter

        - Executa uma vez a cada requisição

        - request  (A requisição HTTP recebida)
        - response (A resposta HTTP que será enviada)
        - filterChain (Cadeias de filtros para continuar o processamento)
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
                                                                   throws ServletException, IOException {
    /*
        - Request.getHeader("Authorization") - pega o cabeçalho Authorization da requisição
        - Inicializa variáveis para armazenar username e tokens
     */
    final String authorizationHeader = request.getHeader("Authorization");
    String username = null;
    String jwt = null;

    /*
        - Verifica se o header existe e começa com Bearer (Bearer = Formato padrão para tokens JWT)
        - substring = remove o Bearer e deixa somente o token
        - jwtUtil.extractUsername(jwt) = remove somente o username do token
    */
    if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
        jwt = authorizationHeader.substring(7);
        username = jwtUtil.extractUsername(jwt);
    }

    // Daqui para baixo vem validações e autenticações

    // Verifica se tem username e não ha autenticação atual no contexto de segurança
    if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
        // Busca detalhes do usuário no banco de dados através do service
        UserDetails userDetails = usuarioService.loadUserByName(username);

        // Valida se o token é válido (se expirou, assinatura correta, etc..)
        if (jwtUtil.validateToken(jwt, userDetails)) {
            /*
                UsernamePasswordAuthenticationToken authenticationToken =...
                    - Cria objeto de autenticação do spring security
                    - parâmetros {
                        - userDetails (Informações do usuário)
                        - null (Credentials)
                        - userDetails.getAuthorities() - Permissões/roles do usuário
             */
            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        }
    }
    filterChain.doFilter(request, response);
    }

}


