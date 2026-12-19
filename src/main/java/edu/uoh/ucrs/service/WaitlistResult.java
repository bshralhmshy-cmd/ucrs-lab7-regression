package edu.uoh.ucrs.service;

public class WaitlistResult {
    private final boolean success;
    private final String message;
    private WaitlistResult(boolean success, String message) { this.success = success; this.message = message; }
    public static WaitlistResult success(String message) { return new WaitlistResult(true, message); }
    public static WaitlistResult failure(String message) { return new WaitlistResult(false, message); }
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}
