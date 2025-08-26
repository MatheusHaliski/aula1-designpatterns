package br.edropp;

import br.edropp.Models.*;

import java.util.List;
import java.util.Scanner;

public class ConsoleApp {

    // Middle man
    private static final ManagerMiddleMan M = new ManagerMiddleMan();

    public static void main(String[] args) {
        // inicializa DB
        Database.get();
        Scanner in = new Scanner(System.in);
        while (true){
            MenuPrinter.printMain();
            switch (in.nextLine()){
                case "1": menuClientes(in); break;
                case "2": menuProdutos(in); break;
                case "3": menuPedidos(in); break;
                case "9": System.out.println("Até mais!"); return;
                default: System.out.println("Opção inválida.");
            }
        }
    }

    // Métodos propositalmente longos e com duplicações

    private static void menuClientes(Scanner in){
        System.out.println("\n--- Clientes ---");
        System.out.println("1- Listar | 2- Criar | 3- Editar | 4- Remover | 9- Voltar");
        String op = in.nextLine();
        if ("1".equals(op)) {
            List<Cliente> list = M.listarClientes();
            list.forEach(System.out::println);
        } else if ("2".equals(op)) {
            Cliente c = new Cliente();
            System.out.print("Nome: "); c.nome = in.nextLine();
            System.out.print("Email: "); c.email = in.nextLine();
            System.out.print("CPF: "); c.cpf = in.nextLine();
            System.out.print("Data nasc (YYYY-MM-DD): "); c.dataNascimento = in.nextLine();
            M.salvarCliente(c);
            System.out.println("Salvo! " + c);
        } else if ("3".equals(op)) {
            System.out.print("ID: "); int id = Integer.parseInt(in.nextLine());
            Cliente c = M.cliente(id);
            if (c == null) { System.out.println("Não encontrado."); return; }
            System.out.print("Nome ("+c.nome+"): "); String t = in.nextLine(); if (!t.isBlank()) c.nome = t;
            System.out.print("Email ("+c.email+"): "); t = in.nextLine(); if (!t.isBlank()) c.email = t;
            System.out.print("CPF ("+c.cpf+"): "); t = in.nextLine(); if (!t.isBlank()) c.cpf = t;
            M.salvarCliente(c); System.out.println("Atualizado!");
        } else if ("4".equals(op)) {
            System.out.print("ID: "); int id = Integer.parseInt(in.nextLine());
            M.excluirCliente(id); System.out.println("Excluído!");
        }
    }

    private static void menuProdutos(Scanner in){
        System.out.println("\n--- Produtos ---");
        System.out.println("1- Listar | 2- Criar | 3- Editar | 4- Remover | 9- Voltar");
        String op = in.nextLine();
        if ("1".equals(op)) {
            M.listarProdutos().forEach(System.out::println);
        } else if ("2".equals(op)) {
            Produto p = new Produto();
            System.out.print("Nome: "); p.nome = in.nextLine();
            System.out.print("CategoriaId (1 Pizza/2 Bebida): "); p.categoriaId = Integer.parseInt(in.nextLine());
            System.out.print("Preço: "); p.preco = Double.parseDouble(in.nextLine());
            p.ativo = true;
            M.salvarProduto(p);
            System.out.println("Salvo! " + p);
        } else if ("3".equals(op)) {
            System.out.print("ID: "); int id = Integer.parseInt(in.nextLine());
            Produto p = M.produto(id);
            if (p == null) { System.out.println("Não encontrado."); return; }
            System.out.print("Nome ("+p.nome+"): "); String t = in.nextLine(); if (!t.isBlank()) p.nome = t;
            System.out.print("Preço ("+p.preco+"): "); t = in.nextLine(); if (!t.isBlank()) p.preco = Double.parseDouble(t);
            M.salvarProduto(p); System.out.println("Atualizado!");
        } else if ("4".equals(op)) {
            System.out.print("ID: "); int id = Integer.parseInt(in.nextLine());
            M.excluirProduto(id); System.out.println("Excluído!");
        }
    }

    private static void menuPedidos(Scanner in){
        System.out.println("\n--- Pedidos ---");
        System.out.println("1- Abrir | 2- Adicionar Item | 3- Listar Itens | 4- Fechar/Cobrar | 5- Cancelar | 9- Voltar");
        String op = in.nextLine();
        if ("1".equals(op)) {
            Pedido p = new Pedido();
            System.out.print("ClienteId: "); p.clienteId = Integer.parseInt(in.nextLine());
            p.status = "ABERTO";
            M.salvarPedido(p);
            System.out.println("Pedido aberto: " + p.id);
        } else if ("2".equals(op)) {
            System.out.print("PedidoId: "); int pid = Integer.parseInt(in.nextLine());
            System.out.print("ProdutoId: "); int prod = Integer.parseInt(in.nextLine());
            System.out.print("Qtd: "); int qtd = Integer.parseInt(in.nextLine());
            Produto pr = M.produto(prod);
            M.adicionarItem(pid, prod, qtd, pr.preco);
            System.out.println("Item adicionado!");
        } else if ("3".equals(op)) {
            System.out.print("PedidoId: "); int pid = Integer.parseInt(in.nextLine());
            M.itens(pid).forEach(it -> System.out.println(it.id + " - prod=" + it.produtoId + " x " + it.quantidade + " = " + (it.quantidade*it.precoUnitario)));
        } else if ("4".equals(op)) {
            System.out.print("PedidoId: "); int pid = Integer.parseInt(in.nextLine());
            Pedido p = M.pedido(pid);
            if (p == null) { System.out.println("Não encontrado."); return; }
            p.imprimirCupomAgora = true; // Temporary Field em uso
            new PedidoRepository().updateStatusAndChargeAndMaybePrintReceiptDependingOnConditions(p, "FECHADO", true, false, true, true);
            System.out.println("Pedido fechado e cobrado. Total: R$ " + p.valorTotal);
        } else if ("5".equals(op)) {
            System.out.print("PedidoId: "); int pid = Integer.parseInt(in.nextLine());
            Pedido p = M.pedido(pid);
            if (p == null) { System.out.println("Não encontrado."); return; }
            new PedidoRepository().updateStatusAndChargeAndMaybePrintReceiptDependingOnConditions(p, "CANCELADO", false, false, false, false);
            System.out.println("Pedido cancelado.");
        }
    }
}
