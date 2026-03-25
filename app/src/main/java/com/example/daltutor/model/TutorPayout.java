package com.example.daltutor.model;

/**
 * Represents a monthly batch payment issued to a tutor on the 1st of the following month.
 */
public class TutorPayout {

    private String paymentId;
    private String tutorId;
    private String month;
    private double amountCAD;
    private String status;
    private long paidAt;
    private int sessionCount;

    public TutorPayout() {}

    public TutorPayout(String paymentId, String tutorId, String month,
                       double amountCAD, String status, long paidAt, int sessionCount) {
        this.paymentId = paymentId;
        this.tutorId = tutorId;
        this.month = month;
        this.amountCAD = amountCAD;
        this.status = status;
        this.paidAt = paidAt;
        this.sessionCount = sessionCount;
    }

    public String getPaymentId()  { return paymentId; }
    public String getTutorId()    { return tutorId; }
    public String getMonth()      { return month; }
    public double getAmountCAD()  { return amountCAD; }
    public String getStatus()     { return status; }
    public long getPaidAt()       { return paidAt; }
    public int getSessionCount()  { return sessionCount; }
}