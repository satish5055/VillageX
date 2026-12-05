package com.villagex.util;

import com.villagex.service.AuthService;

/**
 * CLI utility to create the initial ADMIN user without storing credentials in source code.
 * Usage:
 *   mvn exec:java -Dexec.mainClass=com.villagex.util.AdminBootstrap -Dexec.args="Admin Name admin@example.com StrongPass123"
 * Or via environment variables VILLAGEX_INIT_ADMIN_NAME, VILLAGEX_INIT_ADMIN_EMAIL, VILLAGEX_INIT_ADMIN_PASSWORD.
 */
public final class AdminBootstrap {

    private AdminBootstrap() {
    }

    public static void main(String[] args) {
        String name;
        String email;
        String password;
        if (args.length >= 3) {
            name = String.join(" ", java.util.Arrays.copyOf(args, args.length - 2));
            email = args[args.length - 2];
            password = args[args.length - 1];
        } else {
            name = ConfigUtil.get("VILLAGEX_INIT_ADMIN_NAME", "Platform Admin");
            email = ConfigUtil.get("VILLAGEX_INIT_ADMIN_EMAIL");
            password = ConfigUtil.get("VILLAGEX_INIT_ADMIN_PASSWORD");
        }

        if (email == null || password == null) {
            System.err.println("Provide <fullName> <email> <password> arguments or set VILLAGEX_INIT_ADMIN_EMAIL and VILLAGEX_INIT_ADMIN_PASSWORD.");
            System.exit(1);
        }

        try {
            AuthService authService = new AuthService();
            authService.createAdmin(name, email, password);
            System.out.println("Admin account created successfully for: " + email.trim().toLowerCase());
        } finally {
            HibernateUtil.shutdown();
        }
    }

    public static void bootstrapFromConfigIfNeeded() {
        String email = ConfigUtil.get("VILLAGEX_INIT_ADMIN_EMAIL");
        String password = ConfigUtil.get("VILLAGEX_INIT_ADMIN_PASSWORD");
        if (email == null || password == null) {
            return;
        }
        String name = ConfigUtil.get("VILLAGEX_INIT_ADMIN_NAME", "Platform Admin");
        AuthService authService = new AuthService();
        if (!authService.hasAnyAdmin()) {
            authService.createAdmin(name, email, password);
        }
    }
}
