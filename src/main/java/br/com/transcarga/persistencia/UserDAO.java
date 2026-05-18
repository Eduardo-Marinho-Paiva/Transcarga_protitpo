package br.com.transcarga.persistencia;

import jakarta.persistence.*;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

public class UserDAO {

  public User autenticar(String username, String password) {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      TypedQuery<User> q = em.createQuery("SELECT u FROM User u WHERE u.username = :u", User.class);
      q.setParameter("u", username);
      User user = q.getSingleResult();
      System.out.println(user);

      try {
        // Tenta autenticar usando a verificação segura do BCrypt
        if (BCrypt.checkpw(password, user.getPassword())) {
          return user;
        }
      } catch (IllegalArgumentException e) {
        // Caso a senha salva seja texto puro (como o 'admin123' inserido pelo script SQL inicial)
        if (password.equals(user.getPassword())) {
          return user;
        }
      }
      return null;
    } catch (NoResultException e) {
      return null;
    } finally {
      em.close();
    }
  }

  public boolean cadastrar(String username, String password, String role) {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      // Impede a colisão de chaves primárias verificando a existência prévia do username
      User existing = em.find(User.class, username);
      if (existing != null) {
        return false; // Indica falha: Usuário com este nome já existe
      }

      em.getTransaction().begin();
      User user = new User();
      user.setUsername(username);
      user.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
      user.setRole(role);
      em.persist(user);
      em.getTransaction().commit();
      return true; // Cadastro realizado com sucesso
    } catch (Exception e) {
      if (em.getTransaction().isActive()) {
        em.getTransaction().rollback();
      }
      e.printStackTrace();
      return false;
    } finally {
      em.close();
    }
  }

  public List<User> listar() {
    EntityManager em = JPAUtil.getEntityManager();
    try {
      return em.createQuery("FROM User", User.class).getResultList();
    } catch (Exception e) {
      e.printStackTrace();
      return List.of();
    } finally {
      if (em != null && em.isOpen()) em.close();
    }
  }
}