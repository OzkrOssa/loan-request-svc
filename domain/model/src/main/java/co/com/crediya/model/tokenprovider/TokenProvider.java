package co.com.crediya.model.tokenprovider;

public interface TokenProvider {
    String getEmailFromToken(String token);
    String getRoleFromToken(String token);
    boolean validateToken(String token);
}
