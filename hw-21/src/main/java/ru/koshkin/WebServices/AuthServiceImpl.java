package ru.koshkin.WebServices;

public class AuthServiceImpl implements AuthService {
    @Override
    public boolean authenticate(String login, String password) {
        return login!=null && password!=null && login.equals("admin") && password.equals("admin"); // really simple logic
    }
}
