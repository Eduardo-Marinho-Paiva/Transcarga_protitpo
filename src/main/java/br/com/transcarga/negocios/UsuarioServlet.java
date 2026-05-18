package br.com.transcarga.negocios;

import br.com.transcarga.persistencia.User;
import br.com.transcarga.persistencia.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet(name = "usuario", urlPatterns = {"/usuario", "/listarUsuarios.html", "/cadastrarUsuario.html", "/cadastrarFuncionario.html"})
public class UsuarioServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String uri = request.getRequestURI();
		request.setCharacterEncoding("UTF-8");
		response.setContentType("text/html; charset=UTF-8");
		PrintWriter out = response.getWriter();

		HttpSession session = request.getSession(false);
		User userLogado = (session != null) ? (User) session.getAttribute("user") : null;

		out.println("""
    <!DOCTYPE html>
    <html lang="pt-BR">
    <head>
      <meta charset="UTF-8">
      <meta name="viewport" content="width=device-width, initial-scale=1.0">
      <title>Gerenciamento de Usuários</title>
      <script src="https://cdn.tailwindcss.com"></script>
    </head>
    <body class="bg-slate-50 text-slate-800">
    """);

		// 1. TELA: FORMULÁRIO DE AUTO-CADASTRO DO CLIENTE (PÚBLICO)
		if (uri.endsWith("cadastrarUsuario.html")) {
			if (userLogado != null) {
				out.println(FreteServlet.getNavbar(userLogado));
			}

			boolean erroExiste = request.getParameter("error") != null;

			out.println("""
      <main class="max-w-md mx-auto py-10 px-4">
          <div class="bg-white rounded-lg shadow-md p-8">
              <h2 class="text-2xl font-bold text-center text-blue-600 mb-2">Criar Conta Cliente</h2>
              <p class="text-sm text-slate-500 text-center mb-6">Cadastre-se para solicitar e acompanhar seus fretes</p>
      """);

			if (erroExiste) {
				out.println("<div class='bg-red-100 border border-red-400 text-red-700 px-4 py-2 rounded mb-4 text-sm text-center'>Este nome de usuário já está em uso. Escolha outro.</div>");
			}

			out.println("""
              <form action="usuario" method="post" class="space-y-4">
                  <input type="hidden" name="tipoCadastro" value="CLIENTE_AUTO">
                  <div>
                      <label class="block text-sm font-medium text-slate-700">Nome de Usuário</label>
                      <input type="text" name="username" required class="mt-1 block w-full px-4 py-2 border border-slate-300 rounded-md focus:ring-blue-500 focus:border-blue-500">
                  </div>
                  <div>
                      <label class="block text-sm font-medium text-slate-700">Senha</label>
                      <input type="password" name="password" required class="mt-1 block w-full px-4 py-2 border border-slate-300 rounded-md focus:ring-blue-500 focus:border-blue-500">
                  </div>
                  <button type="submit" class="w-full bg-blue-600 text-white py-2 rounded-md hover:bg-blue-700 font-medium transition">
                      Cadastrar como Cliente
                  </button>
              </form>
      """);
			if (userLogado == null) {
				out.println("<p class='text-center mt-6 text-sm text-slate-600'>Já tem uma conta? <a href='login.html' class='text-blue-600 hover:underline font-medium'>Entrar</a></p>");
			}
			out.println("</div></main></body></html>");
			return;
		}

		// 2. TELA: FORMULÁRIO DE CADASTRO DE COLABORADORES (RESTRITO APENAS PARA ADMIN)
		if (uri.endsWith("cadastrarFuncionario.html")) {
			if (userLogado == null || !"ADMIN".equals(userLogado.getRole())) {
				response.sendRedirect("login.html");
				return;
			}

			out.println(FreteServlet.getNavbar(userLogado));
			boolean erroExiste = request.getParameter("error") != null;

			out.println("""
      <main class="max-w-md mx-auto py-10 px-4">
          <div class="bg-white rounded-lg shadow-md p-8">
              <h2 class="text-2xl font-bold text-slate-800 mb-2">Cadastrar Colaborador</h2>
              <p class="text-sm text-slate-500 mb-6">Área restrita para criação de contas administrativas e operacionais</p>
      """);

			if (erroExiste) {
				out.println("<div class='bg-red-100 border border-red-400 text-red-700 px-4 py-2 rounded mb-4 text-sm text-center'>Este nome de usuário já está cadastrado no sistema.</div>");
			}

			out.println("""
              <form action="usuario" method="post" class="space-y-4">
                  <input type="hidden" name="tipoCadastro" value="INTERNAL_STAFF">
                  <div>
                      <label class="block text-sm font-medium text-slate-700">Usuário</label>
                      <input type="text" name="username" required class="mt-1 block w-full px-4 py-2 border border-slate-300 rounded-md focus:ring-blue-500 focus:border-blue-500">
                  </div>
                  <div>
                      <label class="block text-sm font-medium text-slate-700">Senha</label>
                      <input type="password" name="password" required class="mt-1 block w-full px-4 py-2 border border-slate-300 rounded-md focus:ring-blue-500 focus:border-blue-500">
                  </div>
                  <div>
                      <label class="block text-sm font-medium text-slate-700">Função Organizacional</label>
                      <select name="role" class="mt-1 block w-full px-4 py-2 border border-slate-300 bg-white rounded-md focus:ring-blue-500 focus:border-blue-500">
                          <option value="OPERADOR">OPERADOR (Gestão Operacional)</option>
                          <option value="ADMIN">ADMINISTRADOR (Acesso Total)</option>
                      </select>
                  </div>
                  <button type="submit" class="w-full bg-slate-800 text-white py-2 rounded-md hover:bg-slate-900 font-medium transition">
                      Registrar Colaborador
                  </button>
              </form>
          </div>
      </main>
      </body>
      </html>
      """);
			return;
		}

		// 3. TELA: LISTAGEM DE USUÁRIOS (RESTRITO APENAS PARA ADMIN)
		if (userLogado == null || !"ADMIN".equals(userLogado.getRole())) {
			response.sendRedirect("login.html");
			return;
		}

		out.println(FreteServlet.getNavbar(userLogado));
		List<User> usuarios = new UserDAO().listar();

		out.println("""
    <main class="max-w-4xl mx-auto px-4 py-6">
        <div class="flex justify-between items-center mb-6">
            <h2 class="text-2xl font-bold text-slate-900">Usuários Cadastrados</h2>
            <a href="cadastrarFuncionario.html" class="bg-slate-800 text-white px-4 py-2 rounded-md text-sm font-medium hover:bg-slate-900 transition">
                + Novo Colaborador
            </a>
        </div>
        <div class="bg-white rounded-lg shadow overflow-hidden">
            <table class="w-full text-left border-collapse">
                <thead class="bg-slate-100 border-b text-slate-700 font-medium">
                    <tr>
                        <th class="p-4">Login</th>
                        <th class="p-4">Função / Nível de Acesso</th>
                    </tr>
                </thead>
                <tbody>
    """);

		for (User u : usuarios) {
			String badgeColor = switch (u.getRole()) {
				case "ADMIN" -> "bg-purple-100 text-purple-800";
				case "OPERADOR" -> "bg-blue-100 text-blue-800";
				default -> "bg-green-100 text-green-800";
			};
			out.printf("""
                    <tr class="border-b hover:bg-slate-50 transition">
                        <td class="p-4 font-medium text-slate-900">%s</td>
                        <td class="p-4">
                            <span class="px-2.5 py-1 text-xs font-semibold rounded-full %s">%s</span>
                        </td>
                    </tr>
      """, u.getUsername(), badgeColor, u.getRole());
		}

		out.println("""
                </tbody>
            </table>
        </div>
    </main>
    </body>
    </html>
    """);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws IOException {

		request.setCharacterEncoding("UTF-8");
		String tipoCadastro = request.getParameter("tipoCadastro");
		String username = request.getParameter("username");
		String password = request.getParameter("password");

		String role = "CLIENTE"; // Papel padrão para auto-cadastro

		if ("INTERNAL_STAFF".equals(tipoCadastro)) {
			// Verificação secundária estrutural de segurança no Backend
			HttpSession session = request.getSession(false);
			User userLogado = (session != null) ? (User) session.getAttribute("user") : null;
			if (userLogado == null || !"ADMIN".equals(userLogado.getRole())) {
				response.sendRedirect("login.html");
				return;
			}
			role = request.getParameter("role");
		}

		UserDAO dao = new UserDAO();
		boolean sucesso = dao.cadastrar(username, password, role);

		if (!sucesso) {
			// Redireciona aplicando tratamento amigável de erro conforme o formulário de origem
			if ("INTERNAL_STAFF".equals(tipoCadastro)) {
				response.sendRedirect("cadastrarFuncionario.html?error=exists");
			} else {
				response.sendRedirect("cadastrarUsuario.html?error=exists");
			}
			return;
		}

		// Se o cadastro foi um sucesso
		HttpSession session = request.getSession(false);
		if (session != null && session.getAttribute("user") != null) {
			User userLogado = (User) session.getAttribute("user");
			if ("ADMIN".equals(userLogado.getRole())) {
				response.sendRedirect("listarUsuarios.html");
				return;
			}
		}
		response.sendRedirect("login.html");
	}
}