package br.edropp;

// Classe base "genérica" especulativa: não agrega valor real, mas cria herança à toa.
public abstract class VeryGenericBase<T> {
    public abstract void save(T t);                    // interface alternativa
    public abstract T findById(int id);               // interface alternativa
    public void print(T t) { System.out.println(t); } // quase não usado
}
