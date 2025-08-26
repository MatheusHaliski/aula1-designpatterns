package br.edropp;

import br.edropp.Models.Cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteRepository extends VeryGenericBase<Cliente> {

    // Métodos longos e repetidos (Duplicated Code)
    public void save(Cliente c) {
        try {
            Connection conn = Database.get();
            PreparedStatement ps;
            if (c.id == 0) {
                ps = conn.prepareStatement("INSERT INTO clientes (nome,email,cpf,data_nascimento) VALUES (?,?,?,?)");
                ps.setString(1, c.nome);
                ps.setString(2, c.email);
                ps.setString(3, TextUtils.onlyDigits(c.cpf)); // Feature Envy
                ps.setString(4, c.dataNascimento);
            } else {
                ps = conn.prepareStatement("UPDATE clientes SET nome=?, email=?, cpf=?, data_nascimento=? WHERE id=?");
                ps.setString(1, c.nome);
                ps.setString(2, c.email);
                ps.setString(3, TextUtils.onlyDigits(c.cpf));
                ps.setString(4, c.dataNascimento);
                ps.setInt(5, c.id);
            }
            ps.executeUpdate();
            ps.close();
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    public Cliente findById(int id) {
        try (PreparedStatement ps = Database.get().prepareStatement("SELECT * FROM clientes WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
            return null;
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    public List<Cliente> listAll() {
        List<Cliente> out = new ArrayList<>();
        try (PreparedStatement ps = Database.get().prepareStatement("SELECT * FROM clientes ORDER BY id")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) out.add(map(rs));
        } catch (Exception e) { throw new RuntimeException(e); }
        return out;
    }

    public void delete(int id) {
        try (PreparedStatement ps = Database.get().prepareStatement("DELETE FROM clientes WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private Cliente map(ResultSet rs) throws Exception {
        Cliente c = new Cliente();
        c.id = rs.getInt("id");
        c.nome = rs.getString("nome");
        c.email = rs.getString("email");
        c.cpf = rs.getString("cpf");
        c.dataNascimento = rs.getString("data_nascimento");
        return c;
    }
}
