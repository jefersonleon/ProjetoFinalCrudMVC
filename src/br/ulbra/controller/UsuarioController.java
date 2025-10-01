package br.ulbra.controller;

import br.ulbra.dao.UsuarioDAO;
import br.ulbra.model.Usuario;
import java.sql.SQLException;
import java.util.List;

/**
 * Controller para operações com usuários
 * @author qijef
 */
public class UsuarioController {
    private UsuarioDAO dao = new UsuarioDAO();
    
    public void salvar(Usuario u) throws SQLException {
        // Verifica se o login já existe
        if (dao.existeLogin(u.getLogin())) {
            throw new SQLException("Login já existe no sistema!");
        }
        dao.salvar(u);
    }
    
    public Usuario buscar(int id) throws SQLException {
        return dao.buscarPorId(id);
    }
    
    public List<Usuario> listar() throws SQLException {
        return dao.listar();
    }
    
    public void atualizar(Usuario u) throws SQLException {
        dao.atualizar(u);
    }
    
    public void remover(int id) throws SQLException {
        dao.remover(id);
    }
    
    /**
     * Autentica um usuário no sistema
     * @param login Login do usuário
     * @param senha Senha em texto plano
     * @return Usuario autenticado ou null se login/senha inválidos
     */
    public Usuario autenticar(String login, String senha) throws SQLException {
        if (login == null || login.trim().isEmpty()) {
            throw new SQLException("Login é obrigatório");
        }
        if (senha == null || senha.trim().isEmpty()) {
            throw new SQLException("Senha é obrigatória");
        }
        
        return dao.autenticar(login.trim(), senha);
    }
    
    /**
     * Verifica se existe pelo menos um usuário no sistema
     */
    public boolean existeUsuarios() throws SQLException {
        return !dao.listar().isEmpty();
    }
}