package br.ulbra.dao;

import br.ulbra.model.Produto;
import br.ulbra.model.Fornecedor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para operações com produtos
 */
public class ProdutoDAO extends AbstractDAO {

    public void salvar(Produto p) throws SQLException {
        String sql = "INSERT INTO produto (nome, quantidade, preco, id_fornecedor) VALUES (?, ?, ?, ?)";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getNome());
            ps.setDouble(2, p.getQuantidade());
            ps.setDouble(3, p.getPreco());
            ps.setInt(4, p.getFornecedor().getId());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Falha ao inserir produto.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
            }
        }
    }

    public Produto buscarPorId(int id) throws SQLException {
        String sql = "SELECT p.id, p.nome, p.quantidde, p.preco, f.idfor as f_id, f.nomerazao as Razao,f.nomefantasia as Fantasia,"
                + " f.telefone, f.email "
                + "FROM produto p INNER JOIN fornecedor f ON p.id_fornecedor = f.id WHERE p.id = ?";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Fornecedor f = new Fornecedor(
                            rs.getInt("idfor"),
                            rs.getString("nomerazao"),
                            rs.getString("nomefantasia"),
                            rs.getString("telefone"),
                            rs.getString("email")
                    );
                    return new Produto(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getInt("quantidade"),
                            rs.getDouble("preco"),
                            f
                    );
                }
            }
        }
        return null;
    }

    public List<Produto> listar() throws SQLException {
        String sql = "SELECT p.id, p.nomeProduto, p.quantidade, p.valorUnit, "
                + "f.idfor, f.nomefantasia, f.razao, f.cnpj "
                + "FROM produto p "
                + "INNER JOIN fornecedor f ON p.idfor = f.idfor "
                + "ORDER BY p.nomeProduto";

        List<Produto> lista = new ArrayList<>();

        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Monta fornecedor
                Fornecedor f = new Fornecedor();
                f.setId(rs.getInt("idfor"));
                f.setNomeFantasia(rs.getString("nomefantasia"));
                f.setNomeRazao(rs.getString("nomerazao"));
                f.setTelefone(rs.getString("telefone"));
                f.setEmail(rs.getString("email"));

                // Monta produto
                Produto p = new Produto();
                p.setId(rs.getInt("id"));
                p.setNome(rs.getString("nomeProduto"));
                p.setQuantidade(rs.getInt("quantidade"));
                p.setPreco(rs.getDouble("valorUnit"));
                p.setFornecedor(f); // já seta o objeto fornecedor

                lista.add(p);
            }
        }
        return lista;
    }

    public void atualizar(Produto p) throws SQLException {
        String sql = "UPDATE produto SET nome = ?, quantidade = ?, preco = ?, id_fornecedor = ? WHERE id = ?";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getNome());
            ps.setInt(2, p.getQuantidade());
            ps.setDouble(3, p.getPreco());
            ps.setInt(4, p.getFornecedor().getId());
            ps.setInt(5, p.getId());

            ps.executeUpdate();
        }
    }

    public void remover(int id) throws SQLException {
        String sql = "DELETE FROM produto WHERE id = ?";
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
