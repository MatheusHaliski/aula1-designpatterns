package br.edropp;

import br.edropp.Models.Pedido;
import br.edropp.Models.ItemPedido;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoRepository extends VeryGenericBase<Pedido> {

    public void save(Pedido p) {
        try {
            Connection c = Database.get();
            PreparedStatement ps;
            if (p.id == 0) {
                ps = c.prepareStatement("INSERT INTO pedidos (cliente_id,status,valor_total) VALUES (?,?,?)",
                        Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1, p.clienteId);
                ps.setString(2, p.status);
                ps.setDouble(3, p.valorTotal);
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) p.id = keys.getInt(1);
                ps.close();
            } else {
                ps = c.prepareStatement("UPDATE pedidos SET cliente_id=?, status=?, valor_total=?, atualizado_em=datetime('now') WHERE id=?");
                ps.setInt(1, p.clienteId);
                ps.setString(2, p.status);
                ps.setDouble(3, p.valorTotal);
                ps.setInt(4, p.id);
                ps.executeUpdate();
                ps.close();
            }
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    public void addItem(int pedidoId, int produtoId, int qtd, double preco) {
        try (PreparedStatement ps = Database.get().prepareStatement(
                "INSERT INTO itens_pedido (pedido_id,produto_id,quantidade,preco_unitario) VALUES (?,?,?,?)")) {
            ps.setInt(1, pedidoId); ps.setInt(2, produtoId); ps.setInt(3, qtd); ps.setDouble(4, preco);
            ps.executeUpdate();
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    public List<ItemPedido> listItems(int pedidoId) {
        try (PreparedStatement ps = Database.get().prepareStatement("SELECT * FROM itens_pedido WHERE pedido_id=?")) {
            ps.setInt(1, pedidoId);
            ResultSet rs = ps.executeQuery();
            List<ItemPedido> items = new ArrayList<>();
            while (rs.next()) {
                ItemPedido it = new ItemPedido();
                it.id = rs.getLong("id");
                it.pedidoId = rs.getInt("pedido_id");
                it.produtoId = rs.getInt("produto_id");
                it.quantidade = rs.getInt("quantidade");
                it.precoUnitario = rs.getDouble("preco_unitario");
                items.add(it);
            }
            return items;
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    public Pedido findById(int id) {
        try (PreparedStatement ps = Database.get().prepareStatement("SELECT * FROM pedidos WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Pedido p = new Pedido();
                p.id = rs.getInt("id");
                p.clienteId = rs.getInt("cliente_id");
                p.data = rs.getString("data_pedido");
                p.status = rs.getString("status");
                p.valorTotal = rs.getDouble("valor_total");
                return p;
            }
            return null;
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    public void delete(int id) {
        try (PreparedStatement ps = Database.get().prepareStatement("DELETE FROM pedidos WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    // método enorme (Long Method) com switch de regras (Switch Statements)
    public void updateStatusAndChargeAndMaybePrintReceiptDependingOnConditions(Pedido p, String novoStatus, boolean cobrar, boolean imprimir, boolean baixarEstoque, boolean enviarEmail) {
        try {
            switch (novoStatus) {
                case "FECHADO":
                    p.status = "FECHADO";
                    if (cobrar) { p.valorTotal = PedidoService.recalcularTotal(p.id); PedidoService.cobrarCartao(p.id, p.valorTotal); }
                    if (baixarEstoque) PedidoService.baixarEstoque(p.id);
                    if (imprimir || p.imprimirCupomAgora) PedidoService.imprimirCupom(p.id);
                    if (enviarEmail) PedidoService.enviarEmailConfirmacao(p.id);
                    break;
                case "CANCELADO":
                    p.status = "CANCELADO";
                    PedidoService.estornarPagamentoSeHouver(p.id);
                    break;
                case "ABERTO":
                default:
                    p.status = "ABERTO";
            }
            save(p);
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
