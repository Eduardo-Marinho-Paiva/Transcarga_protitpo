package br.com.transcarga.negocios;

import br.com.transcarga.persistencia.Frete;
import br.com.transcarga.persistencia.JPAUtil;
import br.com.transcarga.persistencia.User;
import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;

@WebServlet(name = "FreteServlet", urlPatterns = {"/FreteServlet", "/listarFretes.html", "/solicitarFrete.html"})
public class FreteServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	// Método utilitário para gerar a barra de navegação comum baseada na Role
	public static String getNavbar(User user) {
		String links = "";
		if ("CLIENTE".equals(user.getRole())) {
			links = """
                <a href="listarFretes.html" class="text-white hover:bg-blue-700 px-3 py-2 rounded-md">Meus Pedidos e Histórico</a>
                <a href="solicitarFrete.html" class="text-white hover:bg-blue-700 px-3 py-2 rounded-md">Solicitar Frete</a>
            """;
		} else {
			links = """
                <a href="index.html" class="text-white hover:bg-blue-700 px-3 py-2 rounded-md">Dashboard</a>
                <a href="listarFretes.html" class="text-white hover:bg-blue-700 px-3 py-2 rounded-md">Gestão de Fretes</a>
            """;
			if ("ADMIN".equals(user.getRole())) {
				links += "<a href='listarUsuarios.html' class='text-white hover:bg-blue-700 px-3 py-2 rounded-md'>Usuários</a>";
			}
		}
		return """
        <nav class="bg-blue-600 shadow-lg mb-8">
            <div class="max-w-7xl mx-auto px-4">
                <div class="flex justify-between h-16 items-center">
                    <div class="text-white font-bold text-xl tracking-wider">TRANSCARGA</div>
                    <div class="flex space-x-4">
                        """ + links + """
                        <a href="login" class="text-blue-200 hover:text-white px-3 py-2 rounded-md ml-4">Sair (%s)</a>
                    </div>
                </div>
            </div>
        </nav>
        """.formatted(user.getUsername());
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		User user = (User) request.getSession().getAttribute("user");
		String uri = request.getRequestURI();
		response.setContentType("text/html; charset=UTF-8");
		PrintWriter out = response.getWriter();

		out.println("<!DOCTYPE html><html lang='pt-BR'><head><meta charset='UTF-8'><title>Fretes</title><script src='https://cdn.tailwindcss.com'></script></head><body class='bg-slate-50'>");
		out.println(getNavbar(user));

		// ROTA: Tela do Cliente para Solicitar Frete
		if (uri.endsWith("solicitarFrete.html")) {
			out.println("""
            <main class="max-w-3xl mx-auto py-10 px-4">
                <div class="bg-white rounded-lg shadow-md p-8">
                    <h2 class="text-2xl font-bold text-slate-800 mb-6">Solicitar Novo Frete</h2>
                    <form action="FreteServlet" method="post" class="space-y-6">
                        <input type="hidden" name="acao" value="solicitar">
                        <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                            <div><label class="block text-sm font-medium">Endereço de Origem</label><input type="text" name="origem" required class="w-full border p-2 rounded"></div>
                            <div><label class="block text-sm font-medium">Endereço de Destino</label><input type="text" name="destino" required class="w-full border p-2 rounded"></div>
                            <div><label class="block text-sm font-medium">Peso Estimado (kg)</label><input type="number" step="0.1" name="peso" required class="w-full border p-2 rounded"></div>
                            <div><label class="block text-sm font-medium">Dimensões (LxAxP cm)</label><input type="text" name="dimensoes" placeholder="Ex: 50x40x30" class="w-full border p-2 rounded"></div>
                        </div>
                        <div><label class="block text-sm font-medium">Descrição da Carga</label><textarea name="descricaoCarga" rows="3" class="w-full border p-2 rounded"></textarea></div>
                        <div class="flex justify-end"><button type="submit" class="bg-blue-600 text-white px-6 py-2 rounded hover:bg-blue-700 font-bold">Enviar Solicitação</button></div>
                    </form>
                </div>
            </main>
            """);
			out.println("</body></html>");
			return;
		}

		// ROTA: Listagem de Fretes (Para todos, mas com filtros de regras)
		EntityManager em = JPAUtil.getEntityManager();
		try {
			List<Frete> fretes;
			if ("CLIENTE".equals(user.getRole())) {
				fretes = em.createQuery("SELECT f FROM Frete f WHERE f.clienteUsername = :u ORDER BY f.id DESC", Frete.class)
						.setParameter("u", user.getUsername())
						.getResultList();
			} else {
				fretes = em.createQuery("SELECT f FROM Frete f ORDER BY f.id DESC", Frete.class).getResultList();
			}

			out.println("<main class='max-w-7xl mx-auto px-4'><h2 class='text-2xl font-bold mb-4'>Gestão de Fretes</h2>");
			out.println("<div class='overflow-x-auto bg-white rounded-lg shadow'><table class='w-full text-left border-collapse'>");
			out.println("<thead class='bg-slate-100 border-b text-slate-700'><tr><th class='p-3'>ID</th><th class='p-3'>Solicitante</th><th class='p-3'>Origem/Destino</th><th class='p-3'>Detalhes</th><th class='p-3'>Status</th><th class='p-3'>Ações</th></tr></thead><tbody>");

			for (Frete f : fretes) {
				out.printf("<tr class='border-b hover:bg-slate-50'>");
				out.printf("<td class='p-3 font-bold text-slate-600'>#%d</td>", f.getId());
				out.printf("<td class='p-3'>%s</td>", f.getClienteUsername());
				out.printf("<td class='p-3 text-sm'><strong>De:</strong> %s<br><strong>Para:</strong> %s</td>", f.getOrigem(), f.getDestino());
				out.printf("<td class='p-3 text-sm'>%.1f kg | %s<br><span class='text-xs text-slate-500'>%s</span></td>", f.getPeso(), f.getDimensoes() != null ? f.getDimensoes() : "", f.getDescricaoCarga());

				// Badge de Status Colorido
				String corStatus = switch (f.getStatus()) {
					case "PENDENTE" -> "bg-orange-100 text-orange-800";
					case "ACEITO", "EM_TRANSITO", "SAINDO_ENTREGA" -> "bg-blue-100 text-blue-800";
					case "ENTREGUE" -> "bg-green-100 text-green-800";
					case "RECUSADO", "CANCELADO" -> "bg-red-100 text-red-800";
					default -> "bg-gray-100 text-gray-800";
				};
				out.printf("<td class='p-3'><span class='px-2 py-1 text-xs font-semibold rounded-full %s'>%s</span>", corStatus, f.getStatus());
				if ("RECUSADO".equals(f.getStatus())) out.printf("<br><span class='text-xs text-red-600'>Motivo: %s</span>", f.getMotivoRecusa());
				if (f.getValor() != null) out.printf("<br><span class='text-xs text-green-700 font-bold'>R$ %.2f</span>", f.getValor());
				out.println("</td>");

				// Coluna de Ações
				out.println("<td class='p-3'>");
				if ("CLIENTE".equals(user.getRole())) {
					if (!"SAINDO_ENTREGA".equals(f.getStatus()) && !"ENTREGUE".equals(f.getStatus()) && !"CANCELADO".equals(f.getStatus()) && !"RECUSADO".equals(f.getStatus())) {
						out.printf("<form method='post' action='FreteServlet' class='inline'><input type='hidden' name='acao' value='cancelar'><input type='hidden' name='id' value='%d'><button class='text-orange-600 font-medium text-sm hover:underline mr-2'>Cancelar Frete</button></form>", f.getId());
					}
					if ("RECUSADO".equals(f.getStatus())) {
						out.printf("<form method='post' action='FreteServlet' class='inline'><input type='hidden' name='acao' value='excluir_cliente'><input type='hidden' name='id' value='%d'><button class='text-red-600 font-medium text-sm hover:underline'>Apagar Histórico</button></form>", f.getId());
					}
				} else {
					// Operador e Admin
					if ("PENDENTE".equals(f.getStatus())) {
						out.printf("""
                           <form method='post' action='FreteServlet' class='mb-2 flex items-center space-x-2'>
                              <input type='hidden' name='acao' value='aceitar'><input type='hidden' name='id' value='%d'>
                              <input type='number' step='0.01' name='valor' placeholder='Valor R$' required class='w-24 border p-1 text-xs rounded'>
                              <input type='date' name='dataPrevisao' required class='w-28 border p-1 text-xs rounded'>
                              <button class='bg-green-600 text-white px-2 py-1 text-xs rounded hover:bg-green-700'>Aceitar</button>
                           </form>
                           <form method='post' action='FreteServlet' class='flex items-center space-x-2'>
                              <input type='hidden' name='acao' value='recusar'><input type='hidden' name='id' value='%d'>
                              <input type='text' name='motivoRecusa' placeholder='Motivo Recusa' required class='w-full border p-1 text-xs rounded'>
                              <button class='bg-red-600 text-white px-2 py-1 text-xs rounded hover:bg-red-700'>Recusar</button>
                           </form>
                        """, f.getId(), f.getId());
					} else if ("ACEITO".equals(f.getStatus())) {
						out.printf("<form method='post' action='FreteServlet'><input type='hidden' name='acao' value='avancar'><input type='hidden' name='novoStatus' value='EM_TRANSITO'><input type='hidden' name='id' value='%d'><button class='bg-blue-600 text-white px-3 py-1 text-xs rounded'>Pôr em Trânsito</button></form>", f.getId());
					} else if ("EM_TRANSITO".equals(f.getStatus())) {
						out.printf("<form method='post' action='FreteServlet'><input type='hidden' name='acao' value='avancar'><input type='hidden' name='novoStatus' value='SAINDO_ENTREGA'><input type='hidden' name='id' value='%d'><button class='bg-blue-600 text-white px-3 py-1 text-xs rounded'>Saiu p/ Entrega</button></form>", f.getId());
					} else if ("SAINDO_ENTREGA".equals(f.getStatus())) {
						out.printf("<form method='post' action='FreteServlet'><input type='hidden' name='acao' value='avancar'><input type='hidden' name='novoStatus' value='ENTREGUE'><input type='hidden' name='id' value='%d'><button class='bg-green-600 text-white px-3 py-1 text-xs rounded'>Confirmar Entrega</button></form>", f.getId());
					}
					// Apenas Admin pode excluir livremente
					if ("ADMIN".equals(user.getRole())) {
						out.printf("<form method='post' action='FreteServlet' class='mt-2'><input type='hidden' name='acao' value='excluir_admin'><input type='hidden' name='id' value='%d'><button class='text-red-600 text-xs hover:underline'>Excluir do Banco</button></form>", f.getId());
					}
				}
				out.println("</td></tr>");
			}
			out.println("</tbody></table></div></main></body></html>");
		} finally {
			em.close();
		}
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		User user = (User) request.getSession().getAttribute("user");
		String acao = request.getParameter("acao");
		EntityManager em = JPAUtil.getEntityManager();

		try {
			em.getTransaction().begin();

			if ("solicitar".equals(acao) && "CLIENTE".equals(user.getRole())) {
				Frete f = new Frete();
				f.setOrigem(request.getParameter("origem"));
				f.setDestino(request.getParameter("destino"));
				f.setPeso(Double.parseDouble(request.getParameter("peso")));
				f.setDimensoes(request.getParameter("dimensoes"));
				f.setDescricaoCarga(request.getParameter("descricaoCarga"));
				f.setClienteUsername(user.getUsername());
				f.setStatus("PENDENTE");
				f.setDataSolicitacao(LocalDate.now());
				em.persist(f);
			} else {
				Long id = Long.parseLong(request.getParameter("id"));
				Frete f = em.find(Frete.class, id);
				if (f != null) {
					if ("aceitar".equals(acao)) {
						f.setStatus("ACEITO");
						f.setValor(Double.parseDouble(request.getParameter("valor")));
						f.setDataPrevisaoChegada(LocalDate.parse(request.getParameter("dataPrevisao")));
					} else if ("recusar".equals(acao)) {
						f.setStatus("RECUSADO");
						f.setMotivoRecusa(request.getParameter("motivoRecusa"));
					} else if ("avancar".equals(acao)) {
						f.setStatus(request.getParameter("novoStatus"));
					} else if ("cancelar".equals(acao) && "CLIENTE".equals(user.getRole())) {
						if (!"SAINDO_ENTREGA".equals(f.getStatus()) && !"ENTREGUE".equals(f.getStatus())) {
							f.setStatus("CANCELADO");
						}
					} else if ("excluir_cliente".equals(acao) && "CLIENTE".equals(user.getRole())) {
						if ("RECUSADO".equals(f.getStatus())) em.remove(f);
					} else if ("excluir_admin".equals(acao) && "ADMIN".equals(user.getRole())) {
						em.remove(f);
					}
				}
			}
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) em.getTransaction().rollback();
			e.printStackTrace();
		} finally {
			em.close();
		}
		response.sendRedirect("listarFretes.html");
	}
}