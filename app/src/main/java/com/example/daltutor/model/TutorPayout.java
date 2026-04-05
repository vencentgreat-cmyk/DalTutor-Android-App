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

    /**
     * @param paymentId unique identifier for this payout
     * @param tutorId the ID of the tutor receiving the payout
     * @param month the month this payout covers (e.g. "2025-03")
     * @param amountCAD the total payout amount in Canadian dollars
     * @param status the current status of the payout (e.g. "PENDING", "PAID")
     * @param paidAt the Unix timestamp of when the payout was issued, or 0 if unpaid
     * @param sessionCount the number of sessions included in this payout
     */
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

    /** @return the unique identifier for this payout */
    public String getPaymentId()  { return paymentId; }

    /** @return the ID of the tutor receiving the payout */
    public String getTutorId()    { return tutorId; }

    /** @return the month this payout covers */
    public String getMonth()      { return month; }

    /** @return the total payout amount in Canadian dollars */
    public double getAmountCAD()  { return amountCAD; }

    /** @return the current status of the payout */
    public String getStatus()     { return status; }

    /** @return the Unix timestamp of when the payout was issued, or 0 if unpaid */
    public long getPaidAt()       { return paidAt; }

    /** @return the number of sessions included in this payout */
    public int getSessionCount()  { return sessionCount; }
}