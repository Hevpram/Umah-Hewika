package com.umahhewika.util;

import com.umahhewika.model.pengguna.Pengguna;

public class Session {

    private static Pengguna currentUser;

    private Session() {
        // Mencegah instansiasi dari luar karena sesi bersifat global (static)
    }

    public static void setUser(Pengguna user) {
        currentUser = user;
    }

    public static Pengguna getUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void clear() {
        currentUser = null;
    }
}