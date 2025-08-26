package br.edropp;

public class TextUtils {
    public static String onlyDigits(String s){ return s == null ? "" : s.replaceAll("\\D",""); }
    public static String repeat(String s, int n){ return s == null? "" : s.repeat(Math.max(0,n)); }
    // métodos quase não usados: Lazy Class
    public static String join3(String a, String b, String c){ return (a+" "+b+" "+c).trim(); } // data clumps?
}
