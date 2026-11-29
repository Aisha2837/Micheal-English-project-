public enum Grade {
    A1(4.00),
    A2(3.60),
    B1(3.20),
    B2(3.00),
    B3(2.80),
    C1(2.60),
    C2(2.40),
    C3(2.00),
    D1(1.60),
    F(0.00),
    NG(0.00);

    //Attribute
    private final double qualityPoints;

    //Constructor
    Grade(double qualityPoints) {
        this.qualityPoints = qualityPoints;
    }

    //Getter
    public double getQualityPoints() {
        return qualityPoints;
    }
}
