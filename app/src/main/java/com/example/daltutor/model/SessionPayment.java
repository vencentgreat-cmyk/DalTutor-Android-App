package com.example.daltutor.model;

/**
 * Represents a confirmed payment from a student for a tutorial session.
 * Written to sessionPayments/{tutorId}/{sessionId} when a student pays.
 */
public class SessionPayment {

    private String sessionId;
    private String tutorId;
    private String studentId;
    private double amountCAD;
    private String month; // "YYYY-MM"
    private boolean paidOut;

    public SessionPayment() {
        // Required for Firebase deserialization
    }

    public SessionPayment(String sessionId, String tutorId, String studentId,
                          double amountCAD, String month) {
        this.sessionId = sessionId;
        this.tutorId = tutorId;
        this.studentId = studentId;
        this.amountCAD = amountCAD;
        this.month = month;
        this.paidOut = false;
    }

    public String getSessionId()  { return sessionId; }
    public String getTutorId()    { return tutorId; }
    public String getStudentId()  { return studentId; }
    public double getAmountCAD()  { return amountCAD; }
    public String getMonth()      { return month; }
    public boolean isPaidOut()    { return paidOut; }
    public void setPaidOut(boolean paidOut) { this.paidOut = paidOut; }
}