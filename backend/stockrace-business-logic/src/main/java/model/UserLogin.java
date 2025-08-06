package model;

import java.time.LocalDateTime;

public class UserLogin extends User{
    private long methodId;
    private String methodName;
    private String salt;
    private String passwordHash;

    public UserLogin() {}
    public UserLogin(long id, String firstName, String lastName, String email,
                     LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime deletedAt,
                     long methodId, String methodName, String salt, String passwordHash) {
        super(id, firstName, lastName, email, createdAt, updatedAt, deletedAt);
        this.methodId = methodId;
        this.methodName = methodName;
        this.salt = salt;
        this.passwordHash = passwordHash;
    }

    public long getMethodId() {
        return methodId;
    }

    public void setMethodId(long methodId) {
        this.methodId = methodId;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
