import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * UserMigration utility
 * - backs up existing users file to users_backup_TIMESTAMP.txt
 * - rewrites users.txt so every user record uses the 6-field format:
 *   username|salt|passwordHash|fullName|email|createdAt
 *
 * For existing (old) entries in the 5-field format (username|passwordHash|fullName|email|createdAt)
 * this utility inserts an empty salt field so the line becomes:
 *   username||passwordHash|fullName|email|createdAt
 *
 * This preserves authentication behavior because the code treats empty salt as SHA256(password).
 */
public class UserMigration {
    private static final String USERS_FILE = "users.txt";

    public static void main(String[] args) {
        try {
            File users = new File(USERS_FILE);
            if (!users.exists()) {
                System.out.println("No users file found to migrate: " + USERS_FILE);
                return;
            }

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String backupName = "users_backup_" + timestamp + ".txt";
            File backup = new File(backupName);

            // copy users -> backup
            try (BufferedInputStream in = new BufferedInputStream(new FileInputStream(users));
                 BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(backup))) {
                byte[] buf = new byte[8192];
                int r;
                while ((r = in.read(buf)) != -1) out.write(buf, 0, r);
            }
            System.out.println("Backup created: " + backupName);

            File temp = new File(USERS_FILE + ".tmp");
            try (BufferedReader reader = new BufferedReader(new FileReader(backup));
                 PrintWriter writer = new PrintWriter(new FileWriter(temp))) {
                String line;
                // update header line to new header format if present
                boolean headerPrinted = false;
                while ((line = reader.readLine()) != null) {
                    if (!headerPrinted && line.startsWith("#")) {
                        // write a new header describing fields
                        writer.println("# users file: username|salt|passwordHash|fullName|email|createdAt");
                        headerPrinted = true;
                        continue;
                    }
                    if (line.trim().isEmpty()) continue;
                    if (line.startsWith("#")) continue; // skip other comments

                    String[] parts = line.split("\\|");
                    if (parts.length == 5) {
                        // old format: username|passwordHash|fullName|email|createdAt
                        String username = parts[0];
                        String passwordHash = parts[1];
                        String fullName = parts[2];
                        String email = parts[3];
                        String createdAt = parts[4];
                        // new format with empty salt
                        String newLine = String.join("|", username, "", passwordHash, fullName, email, createdAt);
                        writer.println(newLine);
                    } else if (parts.length >= 6) {
                        // already in new (or extended) format - keep as-is
                        writer.println(line);
                    } else {
                        // unknown format - skip but log
                        System.out.println("Skipping unknown user line (unexpected format): " + line);
                    }
                }
            }

            // replace original users file
            File orig = new File(USERS_FILE);
            File bak2 = new File(USERS_FILE + ".orig.backup");
            if (!orig.renameTo(bak2)) {
                System.out.println("Warning: could not rename original users file; aborting migration to avoid data loss.");
                temp.delete();
                return;
            }
            if (!temp.renameTo(new File(USERS_FILE))) {
                System.out.println("Error: could not move migrated file into place. Restoring original.");
                bak2.renameTo(orig);
                temp.delete();
                return;
            }

            System.out.println("Migration completed. Original moved to: " + bak2.getName());
            System.out.println("All user records are now in 6-field format (salt may be empty for migrated entries).");
            System.out.println("You should encourage users to reset passwords to enable per-user random salts.");
        } catch (Exception e) {
            System.err.println("Migration failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
