package ru.zakirkuchukov.mesh.service;

public interface AuthService {

    String issueToken(String email, String phone, String password);
}
