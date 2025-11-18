import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RunSql {
    private static List<String> splitSqlStatements(String sql) {
        List<String> result = new ArrayList<>();
        if (sql == null || sql.isEmpty()) return result;
        StringBuilder cur = new StringBuilder();
        boolean inSingle = false;
        boolean inDouble = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;
        int len = sql.length();
        for (int i = 0; i < len; i++) {
            char c = sql.charAt(i);
            char next = (i + 1) < len ? sql.charAt(i + 1) : '\0';
            if (inLineComment) {
                if (c == '\r' || c == '\n') {
                    inLineComment = false;
                    cur.append(c);
                }
                continue;
            }
            if (inBlockComment) {
                if (c == '*' && next == '/') {
                    inBlockComment = false;
                    i++; // skip '/'
                }
                continue;
            }
            // start of comment
            if (!inSingle && !inDouble) {
                if (c == '-' && next == '-') {
                    inLineComment = true;
                    i++; // skip second '-'
                    continue;
                }
                if (c == '/' && next == '*') {
                    inBlockComment = true;
                    i++; // skip '*'
                    continue;
                }
            }
            // string delimiters
            if (c == '\'' && !inDouble) {
                cur.append(c);
                if (inSingle) {
                    if (next == '\'') {
                        cur.append(next);
                        i++;
                    } else {
                        inSingle = false;
                    }
                } else {
                    inSingle = true;
                }
                continue;
            }
            if (c == '"' && !inSingle) {
                cur.append(c);
                if (inDouble) {
                    if (next == '"') {
                        cur.append(next);
                        i++;
                    } else {
                        inDouble = false;
                    }
                } else {
                    inDouble = true;
                }
                continue;
            }
            // statement delimiter
            if (c == ';' && !inSingle && !inDouble) {
                String stmt = cur.toString().trim();
                if (!stmt.isEmpty()) result.add(stmt);
                cur.setLength(0);
                continue;
            }
            cur.append(c);
        }
        String last = cur.toString().trim();
        if (!last.isEmpty()) result.add(last);
        return result;
    }
    public static void main(String[] args) {
        String sqlPath = "database_init.sql";
        String dbFile = "library.db";
        try {
            String sql = new String(Files.readAllBytes(Paths.get(sqlPath)), StandardCharsets.UTF_8);
            // Use a robust splitter that strips comments and ignores semicolons inside string literals
            List<String> stmts = splitSqlStatements(sql);
            Class.forName("org.sqlite.JDBC");
            try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile)) {
                conn.setAutoCommit(false);
                try (Statement st = conn.createStatement()) {
                    System.out.println("Found " + stmts.size() + " statements (parsed).\n");
                    for (int i = 0; i < stmts.size(); i++) {
                        String s = stmts.get(i).trim();
                        System.out.println(String.format("[%02d] -> >>>\n%s\n<<<", i, s));
                    }
                    System.out.println("\n--- Executing statements ---\n");
                    for (int i = 0; i < stmts.size(); i++) {
                        String s = stmts.get(i).trim();
                        if (s.isEmpty()) continue;
                        System.out.println(String.format("Executing [%02d]: %s", i, (s.length() > 120 ? s.substring(0, 120) + "..." : s)));
                        try {
                            st.execute(s);
                        } catch (SQLException ex) {
                            System.err.println("Error executing statement index " + i + ": " + ex.getMessage());
                            System.err.println("Statement was:\n" + s);
                            throw ex;
                        }
                    }
                }
                conn.commit();
            }
            System.out.println("Done. Database created at: " + dbFile);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
