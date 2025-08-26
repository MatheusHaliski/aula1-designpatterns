package br.edropp;

import br.edropp.Models.Produto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoRepository extends VeryGenericBase<Produto> {

    public void save(Produto p) {
        try {
            Connection conn = Database.get();
            PreparedStatement ps;
            if (p.id == 0) {
                ps = conn.prepareStatement("INSERT INTO produtos (nome,categoria_id,preco,ativo) VALUES (?,?,?,?)");
                ps.setString(1, p.nome);
                ps.setInt(2, p.categoriaId);
                ps.setDouble(3, p.preco);
                ps.setInt(4, p.ativo ? 1 : 0);
            } else {
                ps = conn.prepareStatement("UPDATE produtos SET nome=?, categoria_id=?, preco=?, ativo=? WHERE id=?");
                ps.setString(1, p.nome);
                ps.setInt(2, p.categoriaId);
                ps.setDouble(3, p.preco);
                ps.setInt(4, p.ativo ? 1 : 0);
                ps.setInt(5, p.id);
            }
            ps.executeUpdate(); ps.close();
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    public Produto findById(int id) {
        try (PreparedStatement ps = Database.get().prepareStatement("SELECT * FROM produtos WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
            return null;
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    public List<Produto> listAll() {
        List<Produto> out = new ArrayList<>();
        try (PreparedStatement ps = Database.get().prepareStatement("SELECT * FROM produtos ORDER BY id")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) out.add(map(rs));
        } catch (Exception e) { throw new RuntimeException(e); }
        return out;
    }

    public void delete(int id) {
        try (PreparedStatement ps = Database.get().prepareStatement("DELETE FROM produtos WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private Produto map(ResultSet rs) throws Exception {
        Produto p = new Produto();
        p.id = rs.getInt("id");
        p.nome = rs.getString("nome");
        p.categoriaId = rs.getInt("categoria_id");
        p.preco = rs.getDouble("preco");
        p.ativo = rs.getInt("ativo") == 1;
        p.criadoEm = rs.getString("criado_em");
        return p;
    }
}
