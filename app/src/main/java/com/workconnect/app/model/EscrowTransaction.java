package com.workconnect.app.model;

import java.io.Serializable;

public class EscrowTransaction implements Serializable {

    public enum Status {
        PENDING,
        HELD_IN_ESCROW,
        RELEASED_TO_WORKER,
        REFUNDED
    }

    private String transactionId;
    private String jobId;
    private String jobTitle;
    private String employerName;
    private String workerName;
    private double baseLaborFee;
    private double materialsFee;
    private double platformFee;
    private double taxes;
    private double totalAmount;
    private Status status;
    private String paymentMethod;
    private String escrowPartner;
    private String createdAt;
    private String releasedAt;

    public EscrowTransaction() {
        this.status = Status.HELD_IN_ESCROW;
        this.platformFee = 25.0;
        this.taxes = 4.5;
        this.paymentMethod = "UPI Auto-Debit / ICICI Escrow Account";
        this.escrowPartner = "WorkConnect Escrow Trust (RBI Compliant)";
    }

    public EscrowTransaction(String transactionId, String jobId, String jobTitle, String employerName, String workerName,
                             double baseLaborFee, double materialsFee, Status status, String createdAt, String releasedAt) {
        this.transactionId = transactionId;
        this.jobId = jobId;
        this.jobTitle = jobTitle;
        this.employerName = employerName;
        this.workerName = workerName;
        this.baseLaborFee = baseLaborFee;
        this.materialsFee = materialsFee;
        this.platformFee = 25.0;
        this.taxes = 4.5;
        this.totalAmount = baseLaborFee + materialsFee + this.platformFee + this.taxes;
        this.status = status;
        this.paymentMethod = "UPI Auto-Debit / ICICI Escrow Account";
        this.escrowPartner = "WorkConnect Escrow Trust (RBI Compliant)";
        this.createdAt = createdAt;
        this.releasedAt = releasedAt;
    }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getJobId() { return jobId; }
    public void setJobId(String jobId) { this.jobId = jobId; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getEmployerName() { return employerName; }
    public void setEmployerName(String employerName) { this.employerName = employerName; }

    public String getWorkerName() { return workerName; }
    public void setWorkerName(String workerName) { this.workerName = workerName; }

    public double getBaseLaborFee() { return baseLaborFee; }
    public void setBaseLaborFee(double baseLaborFee) {
        this.baseLaborFee = baseLaborFee;
        recalculateTotal();
    }

    public double getMaterialsFee() { return materialsFee; }
    public void setMaterialsFee(double materialsFee) {
        this.materialsFee = materialsFee;
        recalculateTotal();
    }

    public double getPlatformFee() { return platformFee; }
    public void setPlatformFee(double platformFee) {
        this.platformFee = platformFee;
        recalculateTotal();
    }

    public double getTaxes() { return taxes; }
    public void setTaxes(double taxes) {
        this.taxes = taxes;
        recalculateTotal();
    }

    public double getTotalAmount() { return totalAmount; }

    private void recalculateTotal() {
        this.totalAmount = baseLaborFee + materialsFee + platformFee + taxes;
    }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getEscrowPartner() { return escrowPartner; }
    public void setEscrowPartner(String escrowPartner) { this.escrowPartner = escrowPartner; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getReleasedAt() { return releasedAt; }
    public void setReleasedAt(String releasedAt) { this.releasedAt = releasedAt; }
}
