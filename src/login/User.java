package login;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class User {

    // Método que faz a ponte com o banco de dados
    public Connection conectarBD() {
        Connection conn = null;
        try {
            // Atualizei o driver do MySQL porque o antigo com .newInstance() está obsoleto
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Credenciais padrão da atividade
            String url = "jdbc:mysql://127.0.0.1/test?user=lopes&password=123";
            conn = DriverManager.getConnection(url);
        } catch (Exception e) {
            System.out.println("Erro ao conectar no banco: " + e.getMessage());
        }
        return conn;
    }

    public boolean verificarUsuario(String login, String senha) {
        
        // Coloquei as variáveis locais aqui dentro para respeitar o encapsulamento
        boolean result = false; 
        Connection conn = conectarBD();

        // Evita NullPointerException se o banco estiver fora do ar
        if (conn == null) {
            System.out.println("Conexão falhou, não é possível verificar o usuário.");
            return false;
        }

        // Uso do PreparedStatement para eliminar o risco de SQL Injection
        String sql = "SELECT nome FROM usuarios WHERE login = ? AND senha = ?";
        
        // Declarando os recursos fora para conseguir fechar no bloco finally
        PreparedStatement st = null;
        ResultSet rs = null;

        try {
            st = conn.prepareStatement(sql);
            
            // Passando os parâmetros limpando qualquer tentativa de injeção de script
            st.setString(1, login);
            st.setString(2, senha);

            rs = st.executeQuery();

            if (rs.next()) {
                result = true;
                String nome = rs.getString("nome");
                System.out.println("Usuário autenticado com sucesso: " + nome);
            }

        } catch (Exception e) {
            // Exibe o erro real caso a query falhe por algum motivo estrutural
            System.out.println("Erro na execução da Query: " + e.getMessage()); 
        } finally {
            // O bloco finally roda OBRIGATORIAMENTE, mesmo se der erro no try.
            // Isso garante que nenhuma conexão fique presa aberta matando a memória.
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (st != null) st.close(); } catch (Exception e) {}
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }

        return result;
    }
}