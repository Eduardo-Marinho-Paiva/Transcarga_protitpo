package br.com.transcarga.negocios;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import br.com.transcarga.persistencia.User;

@WebFilter("/*")
public class AuthFilter implements Filter {

  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
    HttpServletRequest req = (HttpServletRequest) request;
    HttpServletResponse resp = (HttpServletResponse) response;
    String uri = req.getRequestURI();

    // Libera caminhos públicos de autenticação e registro inicial de clientes
    if (uri.endsWith("login") || uri.endsWith("login.html") || uri.endsWith("cadastrarUsuario.html") || uri.endsWith("usuario")) {
      chain.doFilter(request, response);
      return;
    }

    HttpSession session = req.getSession(false);
    User usuario = (session != null) ? (User) session.getAttribute("user") : null;

    if (usuario == null) {
      resp.sendRedirect("login.html");
      return;
    }

    String role = usuario.getRole();

    // Controle Estrito de Perfis
    if ("CLIENTE".equals(role)) {
      if (uri.contains("solicitarFrete") || uri.contains("listarFretes") || uri.contains("FreteServlet")) {
        chain.doFilter(request, response);
      } else {
        resp.sendRedirect("listarFretes.html");
      }
    } else if ("OPERADOR".equals(role)) {
      // Operadores não criam/visualizam usuários organizacionais
      if (uri.contains("listarUsuarios") || uri.contains("cadastrarFuncionario")) {
        resp.sendRedirect("index.html");
      } else {
        chain.doFilter(request, response);
      }
    } else if ("ADMIN".equals(role)) {
      chain.doFilter(request, response);
    } else {
      resp.sendRedirect("login.html");
    }
  }
}