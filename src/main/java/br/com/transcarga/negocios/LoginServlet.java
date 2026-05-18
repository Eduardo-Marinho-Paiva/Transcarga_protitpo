package br.com.transcarga.negocios;

import br.com.transcarga.persistencia.User;
import br.com.transcarga.persistencia.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet(urlPatterns = {"/login", "/login.html"})
public class LoginServlet extends HttpServlet {

  private static final long serialVersionUID = 1L;

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    String uri = request.getRequestURI();

    // Se a requisição for para fazer logout
    if (uri.endsWith("login") && request.getSession(false) != null) {
      request.getSession().invalidate();
      response.sendRedirect("login.html");
      return;
    }

    // Renderiza a página de login em Tailwind
    response.setContentType("text/html;charset=UTF-8");
    PrintWriter out = response.getWriter();
    boolean erro = request.getParameter("error") != null;

    out.println("""
        <!DOCTYPE html>
        <html lang="pt-BR">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Login - TransCarga</title>
            <script src="https://cdn.tailwindcss.com"></script>
        </head>
        <body class="bg-slate-50 flex items-center justify-center min-h-screen">
            <div class="bg-white p-8 rounded-lg shadow-md w-full max-w-md">
                <div class="text-center mb-8">
                    <h2 class="text-3xl font-bold text-blue-600">TransCarga</h2>
                    <p class="text-slate-500 mt-2">Acesse sua conta para continuar</p>
                </div>
                """);

    if (erro) {
      out.println("<p class='text-red-500 text-sm mb-4 text-center'>Usuário ou senha incorretos.</p>");
    }

    out.println("""
                <form action="login" method="post" class="space-y-6">
                    <div>
                        <label class="block text-sm font-medium text-slate-700">Usuário</label>
                        <input type="text" name="username" required class="mt-1 block w-full px-4 py-2 border border-slate-300 rounded-md focus:ring-blue-500 focus:border-blue-500">
                    </div>
                    <div>
                        <label class="block text-sm font-medium text-slate-700">Senha</label>
                        <input type="password" name="password" required class="mt-1 block w-full px-4 py-2 border border-slate-300 rounded-md focus:ring-blue-500 focus:border-blue-500">
                    </div>
                    <button type="submit" class="w-full flex justify-center py-2 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-blue-600 hover:bg-blue-700">
                        Entrar
                    </button>
                </form>
                <p class="mt-4 text-center text-sm text-slate-600">
                    Não tem conta? <a href="cadastrarUsuario.html" class="text-blue-600 hover:underline">Cadastre-se</a>
                </p>
            </div>
        </body>
        </html>
        """);
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    String u = req.getParameter("username");
    String p = req.getParameter("password");
    User user = new UserDAO().autenticar(u, p);
    if (user != null) {
      req.getSession().setAttribute("user", user);
      resp.sendRedirect("index.html");
    } else {
      resp.sendRedirect("login.html?error=1");
    }
  }
}