package com.gunschine;

public class Usuario {
    private final String login;
    private final String senha;
    private final String proxy;

    public Usuario(String login, String senha, String proxy) {
        this.login = login;
        this.senha = senha;
        this.proxy = proxy;
    }

    public String getLogin() {
        return login;
    }

    public String getSenha() {
        return senha;
    }

    public String getProxy() {
        return proxy;
    }
}
