package br.edropp;

// Classes "anêmicas" (Data Class) com campos públicos e sem validação.
// Também há campos primitivos (Primitive Obsession) e comentários redundantes.

public class Models {

    // Cliente (Data Class)
    public static class Cliente {
        public int id;                 // identificador
        public String nome;            // nome do cliente
        public String email;           // email
        public String cpf;             // cpf sem máscara
        public String dataNascimento;  // data como String (primitive obsession)

        public String toString() {     // muita intimidade com representação textual
            return id + " - " + nome + " (" + cpf + ") - " + email;
        }
    }

    // Produto (Data Class)
    public static class Produto {
        public int id;
        public String nome;
        public int categoriaId;
        public double preco;
        public boolean ativo;
        public String criadoEm;

        @Override public String toString() { return id + " - " + nome + " R$" + preco; }
    }

    // Pedido (Data Class)
    public static class Pedido {
        public int id;
        public int clienteId;
        public String data;
        public String status; // "ABERTO", "FECHADO", "CANCELADO" (como texto)
        public double valorTotal;
        public String atualizadoEm;

        // Temporary Field: usado somente em algumas operações
        public boolean imprimirCupomAgora = false;
    }

    public static class ItemPedido {
        public long id;
        public int pedidoId;
        public int produtoId;
        public int quantidade;
        public double precoUnitario;
    }
}
