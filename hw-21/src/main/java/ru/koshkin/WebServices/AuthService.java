package ru.koshkin.WebServices;

public interface AuthService {
    boolean authenticate(String login, String password);
}
