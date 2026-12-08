package medsys.service;

import medsys.data.PharmacyData;
import medsys.exception.UnauthorizedException;
import medsys.model.Permission;
import medsys.model.User;

import java.util.List;

/**
 * Handles logging in and managing user accounts.
 */
public class AuthService {

    private final PharmacyData data;

    public AuthService(PharmacyData data) {
        this.data = data;
    }

    public User login(String username, String password) throws UnauthorizedException {
        if (username != null) {
            for (User user : data.getUsers().findAll()) {
                if (user.getUsername().equalsIgnoreCase(username.trim()) && user.authenticate(password)) {
                    return user;
                }
            }
        }
        throw new UnauthorizedException("Wrong username or password. Please try again.");
    }

    public List<User> getAllUsers() {
        return data.getUsers().findAll();
    }

    public boolean isUsernameTaken(String username) {
        for (User user : data.getUsers().findAll()) {
            if (user.getUsername().equalsIgnoreCase(username.trim())) {
                return true;
            }
        }
        return false;
    }

    public String generateUserId() {
        return data.nextUserId();
    }

    /** Accepts ANY kind of User (Admin or Pharmacist) - POLYMORPHISM. */
    public void registerUser(User actor, User newUser) throws UnauthorizedException {
        actor.checkPermission(Permission.MANAGE_USERS);
        if (isUsernameTaken(newUser.getUsername())) {
            throw new IllegalArgumentException("Username '" + newUser.getUsername() + "' is already taken.");
        }
        data.getUsers().add(newUser);
    }
}
