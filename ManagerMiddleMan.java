package br.edropp;

import br.edropp.Models.*;

import java.util.List;

public class ManagerMiddleMan {
    private final ClienteRepository cr = new ClienteRepository();
    private final ProdutoRepository pr = new ProdutoRepository();
    private final PedidoRepository  or = new PedidoRepository();

    public void salvarCliente(Cliente c){ cr.save(c); }
    public List<Cliente> listarClientes(){ return cr.listAll(); }
    public Cliente cliente(int id){ return cr.findById(id); }
    public void excluirCliente(int id){ cr.delete(id); }

    public void salvarProduto(Produto p){ pr.save(p); }
    public List<Produto> listarProdutos(){ return pr.listAll(); }
    public Produto produto(int id){ return pr.findById(id); }
    public void excluirProduto(int id){ pr.delete(id); }

    public void salvarPedido(Pedido p){ or.save(p); }
    public Pedido pedido(int id){ return or.findById(id); }
    public void excluirPedido(int id){ or.delete(id); }
    public java.util.List<ItemPedido> itens(int pedidoId){ return or.listItems(pedidoId); }
    public void adicionarItem(int pedidoId, int produtoId, int qtd, double preco){ or.addItem(pedidoId, produtoId, qtd, preco); }
}
