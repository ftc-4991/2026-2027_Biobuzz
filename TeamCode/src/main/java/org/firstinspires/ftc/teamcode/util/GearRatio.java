package org.firstinspires.ftc.teamcode.util;

public class GearRatio {
    public static double planetaryReduction(int sunCount, int ringCount) {
        return (double)(sunCount + ringCount) / sunCount;
    }
    private final double reduction;
    private final GearRatio inverse;

    private GearRatio(double reduction, GearRatio inverse) {
        this.reduction = reduction;
        this.inverse = inverse;
    }
    public GearRatio(double reduction) {
        this.reduction = reduction;
        this.inverse = new GearRatio(1.0 / reduction, this);
    }
    public GearRatio() {
        this(1);
    }

    public double reductionSigned() {
        return this.reduction;
    }
    public double reductionUnsigned() {
        return Math.abs(this.reductionSigned());
    }
    public GearRatio inverse() {
        return this.inverse;
    }

    public Gear gear(double teeth) {
        return new Gear(teeth, this);
    }
    public Sprocket sprocket(double teeth) {
        return new Sprocket(teeth, this);
    }
    public GearRatio planetary(double reduction) {
        return new GearRatio(this.reductionSigned() * reduction);
    }
    public GearRatio then(GearRatio other) {
        return new GearRatio(this.reductionSigned() * other.reductionSigned());
    }
    public GearRatio unsigned() {
        return new GearRatio(Math.abs(this.reductionSigned()));
    }

    public double applySigned(double a) {
        return a * this.inverse().reductionSigned();
    }

    public double applyUnsigned(double a) {
        return a * this.inverse().reductionUnsigned();
    }

    public static class Gear {
        private final double teeth;
        private final GearRatio axle;

        private Gear(double teeth, GearRatio axle) {
            this.teeth = teeth;
            this.axle = axle;
        }

        public GearRatio axle() {
            return axle;
        }

        public Gear gear(double teeth) {
            return new Gear(teeth, new GearRatio(this.axle().reductionSigned() * -teeth / this.teeth));
        }
    }
    public static class Sprocket {
        private final double teeth;
        private final GearRatio axle;

        private Sprocket(double teeth, GearRatio axle) {
            this.teeth = teeth;
            this.axle = axle;
        }

        public GearRatio axle() {
            return axle;
        }

        public GearRatio sprocket(double teeth) {
            return new GearRatio(this.axle().reductionSigned() * teeth / this.teeth);
        }

//        public LinearRelation chain(Measure<DistanceUnit> linkSize) {
//            return LinearRelation.wheelCircumference(linkSize.times(teeth));
//        }
    }
}