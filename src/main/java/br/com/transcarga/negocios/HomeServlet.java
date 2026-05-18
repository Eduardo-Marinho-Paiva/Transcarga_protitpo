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
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;

@WebServlet(name = "HomeServlet", urlPatterns = {"/index.html"})
public class HomeServlet extends HttpServlet {
  private static final long serialVersionUID = 1L;

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    User user = (User) request.getSession().getAttribute("user");

    // Cliente não vê Dashboard, vai direto para as listas dele
    if ("CLIENTE".equals(user.getRole())) {
      response.sendRedirect("listarFretes.html");
      return;
    }

    response.setContentType("text/html;charset=UTF-8");
    PrintWriter out = response.getWriter();

    EntityManager em = JPAUtil.getEntityManager();
    try {
      List<Frete> fretes = em.createQuery("SELECT f FROM Frete f", Frete.class).getResultList();
      LocalDate now = LocalDate.now();
      int currentMonth = now.getMonthValue();
      int currentWeek = now.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear());

      // Cálculos para o Dashboard
      long solicitados = fretes.stream().filter(f -> "PENDENTE".equals(f.getStatus())).count();

      long aceitosSemana = fretes.stream()
              .filter(f -> "ACEITO".equals(f.getStatus()) && f.getDataSolicitacao() != null
                      && f.getDataSolicitacao().get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear()) == currentWeek)
              .count();

      long aceitosMes = fretes.stream()
              .filter(f -> "ACEITO".equals(f.getStatus()) && f.getDataSolicitacao() != null && f.getDataSolicitacao().getMonthValue() == currentMonth)
              .count();

      long entreguesMes = fretes.stream()
              .filter(f -> "ENTREGUE".equals(f.getStatus()) && f.getDataSolicitacao() != null && f.getDataSolicitacao().getMonthValue() == currentMonth)
              .count();

      double faturamentoPrevisto = fretes.stream()
              // A correção está aqui: f.getStatus() != null && ...
              .filter(f -> f.getStatus() != null && List.of("ACEITO", "EM_TRANSITO", "SAINDO_ENTREGA", "ENTREGUE").contains(f.getStatus()))
              .filter(f -> f.getDataSolicitacao() != null && f.getDataSolicitacao().getMonthValue() == currentMonth)
              .mapToDouble(f -> f.getValor() != null ? f.getValor() : 0.0)
              .sum();

      out.println("""
            <!DOCTYPE html>
            <html lang="pt-BR">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Dashboard - TransCarga</title>
                <script src="https://cdn.tailwindcss.com"></script>
            </head>
            <body class="bg-slate-50 text-slate-800">
            """);

      out.println(FreteServlet.getNavbar(user)); // Aproveita a Navbar padronizada do outro Servlet

      out.printf("""
                <main class="max-w-7xl mx-auto py-8 px-4">
                    <h1 class="text-2xl font-bold text-slate-900 mb-6">Visão Geral Operacional (Mês Atual)</h1>
                    
                    <div class="grid grid-cols-1 md:grid-cols-5 gap-6">
                        <div class="bg-white p-6 rounded-lg shadow-sm border border-slate-200">
                            <p class="text-sm font-medium text-slate-500">Aguardando Avaliação</p>
                            <p class="text-3xl font-bold text-orange-600">%d</p>
                        </div>
                        <div class="bg-white p-6 rounded-lg shadow-sm border border-slate-200">
                            <p class="text-sm font-medium text-slate-500">Aceitos (Semana)</p>
                            <p class="text-3xl font-bold text-blue-600">%d</p>
                        </div>
                        <div class="bg-white p-6 rounded-lg shadow-sm border border-slate-200">
                            <p class="text-sm font-medium text-slate-500">Aceitos (Mês)</p>
                            <p class="text-3xl font-bold text-green-600">%d</p>
                        </div>
                        <div class="bg-white p-6 rounded-lg shadow-sm border border-slate-200">
                            <p class="text-sm font-medium text-slate-500">Entregues (Mês)</p>
                            <p class="text-3xl font-bold text-slate-800">%d</p>
                        </div>
                        <div class="bg-white p-6 rounded-lg shadow-sm border border-slate-200">
                            <p class="text-sm font-medium text-slate-500">Faturamento Previsto</p>
                            <p class="text-3xl font-bold text-green-700">R$ %.2f</p>
                        </div>
                    </div>
                </main>
            </body>
            </html>
            """, solicitados, aceitosSemana, aceitosMes, entreguesMes, faturamentoPrevisto);

    } finally {
      em.close();
    }
  }
}