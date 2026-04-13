import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/getQuestions")
public class GetQuestionsServlet extends HttpServlet {
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        String url = "jdbc:mysql://localhost:3306/quiz_app";
        String user = "root";
        String password = "root123"; 

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, user, password);
            Statement stmt = conn.createStatement();
            
            // --- THE FIX: Randomize and limit to 10 questions! ---
            ResultSet rs = stmt.executeQuery("SELECT * FROM Questions ORDER BY RAND() LIMIT 10");

            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            
            while(rs.next()) {
                if(!first) {
                    json.append(",");
                }
                
                String cleanQuestion = rs.getString("question_text").replace("\"", "\\\"");
                String cleanA = rs.getString("option_a").replace("\"", "\\\"");
                String cleanB = rs.getString("option_b").replace("\"", "\\\"");
                String cleanC = rs.getString("option_c").replace("\"", "\\\"");
                String cleanD = rs.getString("option_d").replace("\"", "\\\"");
                
                json.append("{");
                json.append("\"id\":").append(rs.getInt("id")).append(",");
                json.append("\"question\":\"").append(cleanQuestion).append("\",");
                json.append("\"optionA\":\"").append(cleanA).append("\",");
                json.append("\"optionB\":\"").append(cleanB).append("\",");
                json.append("\"optionC\":\"").append(cleanC).append("\",");
                json.append("\"optionD\":\"").append(cleanD).append("\",");
                json.append("\"answer\":\"").append(rs.getString("correct_answer")).append("\"");
                json.append("}");
                first = false;
            }
            json.append("]");
            
            out.print(json.toString());
            
            rs.close();
            stmt.close();
            conn.close();
            
        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"error\": \"Database connection failed.\"}");
        }
    }
}