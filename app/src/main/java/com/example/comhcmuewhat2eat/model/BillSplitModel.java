package com.example.comhcmuewhat2eat.model;

/**
 * [MVC - MODEL] Nghiệp vụ chia tiền nhóm (Mở rộng từ TipCalculator).
 * Tính tiền tip, tổng hóa đơn, chia đều mỗi người (chặn số âm & số người < 1) và làm tròn lên bội số 1.000đ.
 */
public class BillSplitModel {
    private double billAmount;
    private double tipPercent;
    private int peopleCount;
    private boolean roundToThousand;

    public BillSplitModel() {
        this.billAmount = 0;
        this.tipPercent = 0;
        this.peopleCount = 1;
        this.roundToThousand = false;
    }

    public void setBillAmount(double billAmount) {
        this.billAmount = Math.max(0, billAmount);
    }

    public void setTipPercent(double tipPercent) {
        this.tipPercent = Math.max(0, tipPercent);
    }

    public void setPeopleCount(int peopleCount) {
        this.peopleCount = Math.max(1, peopleCount);
    }

    public void setRoundToThousand(boolean roundToThousand) {
        this.roundToThousand = roundToThousand;
    }

    public boolean isRoundToThousand() {
        return roundToThousand;
    }

    public int getPeopleCount() {
        return peopleCount;
    }

    public double getTipAmount() {
        return billAmount * (tipPercent / 100.0);
    }

    public double getTotalAmount() {
        return billAmount + getTipAmount();
    }

    public double getPerPersonAmount() {
        double raw = getTotalAmount() / peopleCount;
        if (roundToThousand && raw > 0) {
            return Math.ceil(raw / 1000.0) * 1000.0;
        }
        return raw;
    }
}
