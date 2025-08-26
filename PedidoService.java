package br.edropp;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PedidoService {

    public static double recalcularTotal(int pedidoId){
        double total = 0;
        try (PreparedStatement ps = Database.get().prepareStatement("SELECT quantidade, preco_unitario FROM itens_pedido WHERE pedido_id=?")) {
            ps.setInt(1, pedidoId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) total += rs.getInt(1) * rs.getDouble(2);
        } catch (Exception e) { throw new RuntimeException(e); }
        try (PreparedStatement ps2 = Database.get().prepareStatement("UPDATE pedidos SET valor_total=? WHERE id=?")) {
            ps2.setDouble(1, total); ps2.setInt(2, pedidoId); ps2.executeUpdate();
        } catch (Exception e) { throw new RuntimeException(e); }
        return total;
    }

    public static void cobrarCartao(int pedidoId, double valor){
        // Simulação de cobrança (comentários supérfluos)
        System.out.println("Cobrando R$ " + valor + " do pedido " + pedidoId + " ... OK");
    }

    public static void baixarEstoque(int pedidoId){
        try (PreparedStatement ps = Database.get().prepareStatement(
                "SELECT produto_id, quantidade FROM itens_pedido WHERE pedido_id=?")) {
            ps.setInt(1, pedidoId);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                int pid = rs.getInt(1);
                int q = rs.getInt(2);
                Database.get().createStatement().executeUpdate(
                        "UPDATE estoque SET quantidade = quantidade - " + q + " WHERE produto_id = " + pid);
            }
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    public static void imprimirCupom(int pedidoId){ System.out.println("[CUPOM] Pedido " + pedidoId + " impresso."); }
    public static void enviarEmailConfirmacao(int pedidoId){ System.out.println("[EMAIL] Confirmacao enviada para pedido " + pedidoId); }
    public static void estornarPagamentoSeHouver(int pedidoId){ System.out.println("[PAGAMENTO] Estorno (se houver) para pedido " + pedidoId); }
}
