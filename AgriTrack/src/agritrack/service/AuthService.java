package agritrack.service;

import agritrack.dao.UserDAO;
import agritrack.model.User;

import java.sql.SQLException;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    // Returns the logged-in user, or null if the details are wrong
    public User login(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return null;
        }
        return userDAO.findByUsername(username.trim(), password);
    }
}