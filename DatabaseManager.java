import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DatabaseManager {
    private PrintWriter fileWriter;
    private static final String LOG_FILE = "transactions_backup.txt";
    private static final String USERS_FILE = "users.txt";
    private static final String HEADER = "TRANSACTION LOG - Library Billing System\n" +
                                         "==========================================\n";

    public DatabaseManager() {
        // Initialize file-based transaction log
        try {
            File logFile = new File(LOG_FILE);
            if (!logFile.exists()) {
                fileWriter = new PrintWriter(new FileWriter(LOG_FILE, false));
                fileWriter.println(HEADER);
                fileWriter.println("Generated: " + new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()));
                fileWriter.println("==========================================\n");
            } else {
                fileWriter = new PrintWriter(new FileWriter(LOG_FILE, true));
            }
            fileWriter.flush();
            System.out.println("✓ Transaction log ready!");
        } catch (IOException ex) {
            System.out.println("⚠ Warning: Could not initialize transaction log!");
        }
    }

    // -----------------------
    // User management methods
    // -----------------------

    // Register a new user. Returns true if registration successful, false if username exists or error.
    public synchronized boolean registerUser(String fullName, String email, String username, String password) {
        try {
            // ensure users file exists
            File ufile = new File(USERS_FILE);
            if (!ufile.exists()) {
                PrintWriter pw = new PrintWriter(new FileWriter(USERS_FILE, false));
                pw.println("# users file: username|salt|passwordHash|fullName|email|createdAt");
                pw.flush();
                pw.close();
            }

            // check for existing username
            BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("#") || line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 1 && parts[0].equalsIgnoreCase(username)) {
                    reader.close();
                    return false; // username exists
                }
            }
            reader.close();

            // append new user
            String createdAt = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
            // generate per-user salt and store salt + saltedHash
            String salt = generateSalt();
            String hash = hashWithSalt(salt, password);
            String record = String.format("%s|%s|%s|%s|%s|%s", username, salt, hash, fullName.replaceAll("\\|", " "), email.replaceAll("\\|", " "), createdAt);

            PrintWriter out = new PrintWriter(new FileWriter(USERS_FILE, true));
            out.println(record);
            out.flush();
            out.close();
            return true;
        } catch (IOException ex) {
            System.err.println("⚠ Error registering user: " + ex.getMessage());
            return false;
        }
    }

    // Authenticate user by username and password. Returns true if credentials match.
    public synchronized boolean authenticateUser(String username, String password) {
        // keep existing method for compatibility
        return authenticateUserWithStatus(username, password).authenticated;
    }

    // Result holder for authentication with migration hint
    public static class AuthResult {
        public final boolean authenticated;
        public final boolean needsPasswordReset; // true if user authenticated with old format (no salt)

        public AuthResult(boolean authenticated, boolean needsPasswordReset) {
            this.authenticated = authenticated;
            this.needsPasswordReset = needsPasswordReset;
        }
    }

    // Authenticate and indicate whether the user needs to reset password (empty salt)
    public synchronized AuthResult authenticateUserWithStatus(String username, String password) {
        try {
            File ufile = new File(USERS_FILE);
            if (!ufile.exists()) return new AuthResult(false, false);

            BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("#") || line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 2) {
                    String u = parts[0];
                    if (!u.equalsIgnoreCase(username)) continue;
                    if (parts.length >= 6) {
                        // new format
                        String salt = parts[1];
                        String storedHash = parts[2];
                        String computed = hashWithSalt(salt, password);
                        if (storedHash.equalsIgnoreCase(computed)) {
                            reader.close();
                            return new AuthResult(true, false);
                        }
                    } else {
                        // old format
                        String storedHash = parts[1];
                        String computed = hashPassword(password);
                        if (storedHash.equalsIgnoreCase(computed)) {
                            reader.close();
                            return new AuthResult(true, true); // needs reset to adopt salt
                        }
                    }
                }
            }
            reader.close();
            return new AuthResult(false, false);
        } catch (IOException ex) {
            System.err.println("⚠ Error authenticating user: " + ex.getMessage());
            return new AuthResult(false, false);
        }
    }

    // Update user's password by generating a new salt and salted hash; preserves other fields.
    // Returns true on success.
    public synchronized boolean updateUserPassword(String username, String newPassword) {
        File ufile = new File(USERS_FILE);
        if (!ufile.exists()) return false;
        File temp = new File(USERS_FILE + ".tmp");
        boolean updated = false;
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE));
             PrintWriter writer = new PrintWriter(new FileWriter(temp))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                if (line.startsWith("#")) {
                    writer.println(line);
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length >= 1 && parts[0].equalsIgnoreCase(username)) {
                    // parse existing fields to preserve fullName,email,createdAt when possible
                    String fullName = "";
                    String email = "";
                    String createdAt = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
                    if (parts.length >= 6) {
                        fullName = parts[3];
                        email = parts[4];
                        createdAt = parts[5];
                    } else if (parts.length == 5) {
                        fullName = parts[2];
                        email = parts[3];
                        createdAt = parts[4];
                    }
                    String salt = generateSalt();
                    String hash = hashWithSalt(salt, newPassword);
                    String newLine = String.join("|", username, salt, hash, fullName.replaceAll("\\|", " "), email.replaceAll("\\|", " "), createdAt);
                    writer.println(newLine);
                    updated = true;
                } else {
                    writer.println(line);
                }
            }
        } catch (IOException e) {
            System.err.println("⚠ Error updating user password: " + e.getMessage());
            return false;
        }

        // replace file
        File orig = new File(USERS_FILE);
        File backup = new File(USERS_FILE + ".bak" + System.currentTimeMillis());
        if (!orig.renameTo(backup)) {
            System.err.println("⚠ Could not backup original users file; aborting password update.");
            temp.delete();
            return false;
        }
        if (!temp.renameTo(new File(USERS_FILE))) {
            System.err.println("⚠ Could not move updated users file into place; restoring backup.");
            backup.renameTo(orig);
            temp.delete();
            return false;
        }
        System.out.println("✓ Updated password for user: " + username);
        return updated;
    }

    // Simple SHA-256 password hashing utility
    private String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            // fallback to plain password (not recommended)
            return password;
        }
    }

    // Generate a per-user random salt (hex)
    private String generateSalt() {
        try {
            java.security.SecureRandom sr = java.security.SecureRandom.getInstanceStrong();
            byte[] salt = new byte[16];
            sr.nextBytes(salt);
            StringBuilder sb = new StringBuilder();
            for (byte b : salt) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            // fallback to weaker RNG
            java.util.Random r = new java.util.Random();
            byte[] salt = new byte[16];
            r.nextBytes(salt);
            StringBuilder sb = new StringBuilder();
            for (byte b : salt) sb.append(String.format("%02x", b));
            return sb.toString();
        }
    }

    // Hash password with salt: SHA256( salt + password )
    private String hashWithSalt(String saltHex, String password) {
        try {
            String combined = saltHex + password;
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(combined.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return hashPassword(password);
        }
    }

    // Save transaction to log file
    public boolean saveTransaction(String bookName, String issueDate, String returnDate, 
                                   long totalDays, long overdueDays, double fineAmount) {
        try {
            if (fileWriter == null) {
                fileWriter = new PrintWriter(new FileWriter(LOG_FILE, true));
            }
            
            String timestamp = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
            String transaction = String.format("[%s] Book: %s | Issue: %s | Return: %s | Days: %d | Overdue: %d | Fine: Rs.%.2f%n",
                    timestamp, bookName, issueDate, returnDate, totalDays, overdueDays, fineAmount);
            
            fileWriter.print(transaction);
            fileWriter.flush();
            System.out.println("✓ Transaction saved!");
            return true;
        } catch (IOException e) {
            System.err.println("⚠ Error saving transaction!");
            return false;
        }
    }

    // Retrieve all transactions from log
    public void getAllTransactions() {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(LOG_FILE));
            String line;
            System.out.println("\n=== Transaction History ===");
            while ((line = reader.readLine()) != null) {
                if (line.contains("[")) {
                    System.out.println(line);
                }
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("No transaction history found.");
        }
    }

    // Simple model representing a saved transaction
    public static class Transaction {
        public final String timestamp;
        public final String bookName;
        public final String issueDate;
        public final String returnDate;
        public final long totalDays;
        public final long overdueDays;
        public final double fineAmount;

        public Transaction(String timestamp, String bookName, String issueDate, String returnDate,
                           long totalDays, long overdueDays, double fineAmount) {
            this.timestamp = timestamp;
            this.bookName = bookName;
            this.issueDate = issueDate;
            this.returnDate = returnDate;
            this.totalDays = totalDays;
            this.overdueDays = overdueDays;
            this.fineAmount = fineAmount;
        }
    }

    // Parse and return transactions from the log file in order (oldest first).
    public java.util.List<Transaction> getTransactionsList() {
        java.util.List<Transaction> list = new java.util.ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(LOG_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.contains("[") || !line.contains("Book:")) continue;
                try {
                    // Example line format:
                    // [dd/MM/yyyy HH:mm:ss] Book: <bookName> | Issue: <issue> | Return: <return> | Days: %d | Overdue: %d | Fine: Rs.%.2f
                    int tStart = line.indexOf('[');
                    int tEnd = line.indexOf(']');
                    String ts = (tStart >= 0 && tEnd > tStart) ? line.substring(tStart + 1, tEnd).trim() : "";

                    String rest = line.substring(tEnd + 1).trim();
                    // split by '|'
                    String[] parts = rest.split("\\|\\s*");
                    String bookName = "";
                    String issue = "";
                    String ret = "";
                    long days = 0;
                    long overdue = 0;
                    double fineAmt = 0.0;
                    for (String p : parts) {
                        p = p.trim();
                        if (p.startsWith("Book:")) bookName = p.substring("Book:".length()).trim();
                        else if (p.startsWith("Issue:")) issue = p.substring("Issue:".length()).trim();
                        else if (p.startsWith("Return:")) ret = p.substring("Return:".length()).trim();
                        else if (p.startsWith("Days:")) {
                            try { days = Long.parseLong(p.substring("Days:".length()).trim()); } catch (Exception ex) { days = 0; }
                        } else if (p.startsWith("Overdue:")) {
                            try { overdue = Long.parseLong(p.substring("Overdue:".length()).trim()); } catch (Exception ex) { overdue = 0; }
                        } else if (p.startsWith("Fine:")) {
                            // e.g. Fine: Rs.10.00 or Fine: Rs.10
                            String s = p.substring("Fine:".length()).trim();
                            s = s.replace("Rs.", "").replace("Rs", "");
                            try { fineAmt = Double.parseDouble(s); } catch (Exception ex) { fineAmt = 0.0; }
                        }
                    }
                    list.add(new Transaction(ts, bookName, issue, ret, days, overdue, fineAmt));
                } catch (Exception ex) {
                    // skip malformed line
                }
            }
        } catch (IOException e) {
            // no file — return empty list
        }
        return list;
    }

    // Close file writer
    public void closeConnection() {
        try {
            if (fileWriter != null) {
                fileWriter.close();
                System.out.println("✓ Transaction log closed!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Get connection (not used in file-based system)
    public Object getConnection() {
        return null;
    }
}
