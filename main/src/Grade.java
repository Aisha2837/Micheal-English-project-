public enum Grade {

    A1(4.00, true),
    A2(3.60, true),
    B1(3.20, true),
    B2(3.00, true),
    B3(2.80, true),
    C1(2.60, true),
    C2(2.40, true),
    C3(2.00, true),
    D1(1.60, true),
    F(0.00, true),
    NG(0.00, true),
    P(0.00, false),
    N(0.00, false);

    private final double qualityPoints;
    private final boolean countsTowardsQCA;

    Grade(double qualityPoints, boolean countsTowardsQCA) {
        this.qualityPoints = qualityPoints;
        this.countsTowardsQCA = countsTowardsQCA;
    }

    public double getQualityPoints() {
        return qualityPoints;
    }

    public boolean countsTowardsQCA() {
        return countsTowardsQCA;
    }
}