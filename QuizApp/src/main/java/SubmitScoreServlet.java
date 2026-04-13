import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/submitScore")
public class SubmitScoreServlet extends HttpServlet {
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // --- DETECTIVE LOGS START ---
        System.out.println("\n--- SubmitScoreServlet TRIGGERED ---");
        
        // 1. Check if the session exists at all
        HttpSession session = request.getSession(false);
        if (session == null) {
            System.out.println("❌ ERROR: Session is completely NULL. The user bypassed login.");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return; 
        }
        
        // 2. Check if the user name is saved in the session
        String playerName = (String) session.getAttribute("loggedInUser");
        if (playerName == null) {
            System.out.println("❌ ERROR: Session exists, but 'loggedInUser' is missing.");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return; 
        }
        
        System.out.println("✅ SUCCESS: User identified as: " + playerName);
        
        // 3. Check if the score actually arrived from the HTML
        String scoreStr = request.getParameter("score"); 
        System.out.println("✅ SUCCESS: Score received from HTML: " + scoreStr);
        
        try {
            int score = Integer.parseInt(scoreStr); 
            
            System.out.println("🔄 Attempting to connect to database...");
            Class.forName("com.mysql.cj.jdbc.Driver");
            // ⚠️ WARNING: DO NOT FORGET TO CHANGE YOUR PASSWORD BELOW ⚠️
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/quiz_app", "root", "root123"); 
            
            String sql = "INSERT INTO Results (player_name, score) VALUES (?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, playerName);
            pstmt.setInt(2, score); 
            
            int rows = pstmt.executeUpdate();
            System.out.println("✅ SUCCESS: Score saved to database! Rows affected: " + rows);
            
            pstmt.close();
            conn.close();
            
            // Tell the frontend to go to the leaderboard
            response.getWriter().print("{\"status\":\"success\"}");
            System.out.println("--- Submission Complete ---\n");
            
        } catch (Exception e) {
            System.out.println("❌ CRITICAL DATABASE ERROR:");
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR); 
            response.getWriter().print("{\"status\":\"error\"}");
        }
    }
}