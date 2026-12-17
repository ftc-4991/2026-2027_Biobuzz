package org.firstinspires.ftc.teamcode.autonomous;


import com.pedropathing.follower.Follower;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Point;

import java.util.function.DoubleSupplier;

public class TargetHeading {

    //These hives are named based on whether they start w/ nectar (top) or not (bottom)
    public static final Point BLUE_TOP_HIVE = new Point(82.542, 82.542);
    public static final Point BLUE_BOTTOM_HIVE = new Point(82.542, 58.958);
    public static final Point RED_TOP_HIVE = new Point (58.958, 82.542);
    public static final Point RED_BOTTOM_HIVE = new Point (58.958, 58.958);
    private Point robotPoint; // may be redundant
    private Point cornerPoint; //should use the x value of the robotPoint and the Y value of the hive point

    private DoubleSupplier currentHeading;
    private double targetHeading;
    private double rawTargetHeading;
    private double hypotenuseDistance;
    private double xDistance;
    private double yDistance;

    private double upperAngleLimit;
    private double lowerAngleLimit;
    private Telemetry telemetry;

    private Follower follower;

    private DoubleSupplier robotX;
    private DoubleSupplier robotY;
    private double robotHeading;
    public enum Alliance {
        RED, BLUE
    }
    public enum Quadrant {
        QUADRANT1, QUADRANT2, QUADRANT3, QUADRANT4
    }
    public enum TargetHive {
        TOP_HIVE, BOTTOM_HIVE
    }
    private Alliance alliance;
    private Quadrant quadrant;
    private TargetHive targetHive;

    public TargetHeading(Follower f, Alliance a, Telemetry t) {
        telemetry = t;
        alliance = a;
        this.follower = f;
        currentHeading = () -> f.pose().heading();
        robotX = () -> f.pose().x();
        robotY = () -> f.pose().y();
        robotPoint = new Point(robotX.getAsDouble(), robotY.getAsDouble());
        setDistances();
    }


    private void setDistances() {
        //ensures the values being used are up to date with when the method was called
        determineQuadrant();
        updateRobotPoint();

        //sets the third point in the triangle (that makes it a right angle)
        //The corner point uses the y of the robot and the x of the hive, with the x based on the quadrant the robot is in.
        if (quadrant == Quadrant.QUADRANT3) {
            //Red Top
            cornerPoint = new Point(RED_TOP_HIVE.getX(), robotY.getAsDouble());
            //Sets the distances of the triangle
            yDistance = Math.abs(robotPoint.getY() - cornerPoint.getY());
            xDistance = Math.abs(cornerPoint.getX() - RED_TOP_HIVE.getX());
            hypotenuseDistance = Math.abs(Math.sqrt(Math.pow(xDistance, 2) + Math.pow(yDistance, 2)));

        } else if (quadrant == Quadrant.QUADRANT2) {
            //Red Bottom
            cornerPoint = new Point(RED_BOTTOM_HIVE.getX(), robotY.getAsDouble());
            //Sets the distances of the triangle
            yDistance = Math.abs(robotPoint.getY() - cornerPoint.getY());
            xDistance = Math.abs(cornerPoint.getX() - RED_BOTTOM_HIVE.getX());
            hypotenuseDistance = Math.abs(Math.sqrt(Math.pow(xDistance, 2) + Math.pow(yDistance, 2)));

        } else if (quadrant == Quadrant.QUADRANT1) {
            //Blue Top
            cornerPoint = new Point(BLUE_TOP_HIVE.getX(), robotY.getAsDouble());
            //Sets the distances of the triangle
            yDistance = Math.abs(robotPoint.getY() - cornerPoint.getY());
            xDistance = Math.abs(cornerPoint.getX() - BLUE_TOP_HIVE.getX());
            hypotenuseDistance = Math.abs(Math.sqrt(Math.pow(xDistance, 2) + Math.pow(yDistance, 2)));

        } else if (quadrant == Quadrant.QUADRANT4) {
            //Blue Bottom
            cornerPoint = new Point(BLUE_BOTTOM_HIVE.getX(), robotY.getAsDouble());
            //Sets the distances of the triangle
            yDistance = Math.abs(robotPoint.getY() - cornerPoint.getY());
            xDistance = Math.abs(cornerPoint.getX() - BLUE_BOTTOM_HIVE.getX());
            hypotenuseDistance = Math.abs(Math.sqrt(Math.pow(xDistance, 2) + Math.pow(yDistance, 2)));

        }

    }

    private void updateRobotPoint() {
        robotX = () -> follower.pose().x();
        robotY = () -> follower.pose().y();
        robotPoint = new Point(robotX.getAsDouble(), robotY.getAsDouble());
    }

    private void determineQuadrant() {
        robotX = () -> follower.pose().x();
        robotY = () -> follower.pose().y();
        //for RED alliance
        if (alliance == Alliance.RED && robotY.getAsDouble() > RED_TOP_HIVE.getY()) {
            targetHive = TargetHive.TOP_HIVE;
            quadrant = Quadrant.QUADRANT3;
        } else if (alliance == Alliance.RED && robotY.getAsDouble() < RED_BOTTOM_HIVE.getY()) {
            targetHive = TargetHive.BOTTOM_HIVE;
            quadrant = Quadrant.QUADRANT2;
        } else {
            telemetry.addLine("The Robot is not in a good position to shoot. Please Reposition and try again.");
            telemetry.update();
        }
        //for BLUE alliance
        if (alliance == Alliance.BLUE && robotY.getAsDouble() > BLUE_TOP_HIVE.getY()) {
            targetHive = TargetHive.TOP_HIVE;
            quadrant = Quadrant.QUADRANT1;
        } else if (alliance == Alliance.BLUE && robotY.getAsDouble() < BLUE_BOTTOM_HIVE.getY()) {
            targetHive = TargetHive.BOTTOM_HIVE;
            quadrant = Quadrant.QUADRANT4;
        } else {
            telemetry.addLine("The Robot is not in a good position to shoot. Please Reposition and try again.");
            telemetry.update();
        }

    }

    private void determineRawTargetHeading() {
        scaleTriangle();

        if (quadrant == Quadrant.QUADRANT1) {
            //Blue Top
            rawTargetHeading = Math.asin( xDistance/hypotenuseDistance);
        } else if (quadrant == Quadrant.QUADRANT2) {
            //Red Bottom
            rawTargetHeading =  Math.asin(xDistance/hypotenuseDistance);
        } else if (quadrant == Quadrant.QUADRANT3) {
            //Red Top
            rawTargetHeading =  Math.atan(yDistance/xDistance);
        } else if (quadrant == Quadrant.QUADRANT4) {
            //Blue Bottom
            rawTargetHeading =  Math.acos(yDistance/hypotenuseDistance);
        }
    }
    private void scaleTriangle() {
        setDistances();
        xDistance = xDistance / hypotenuseDistance;
        yDistance = yDistance / hypotenuseDistance;
        hypotenuseDistance = 1; //Itself divided by itself
    }

    private void determineAngleLimits() {

        currentHeading = () -> follower.pose().heading();

        upperAngleLimit = currentHeading.getAsDouble() + 90;
        lowerAngleLimit = currentHeading.getAsDouble() - 90;

    }
    public double getValidTargetHeading() {
        determineAngleLimits();
        determineRawTargetHeading();

        if (rawTargetHeading > upperAngleLimit || rawTargetHeading < lowerAngleLimit) {
            telemetry.addData("Is the target angle w/in a forward 180 degree arc of the robot? ", false);
            return follower.pose().heading();
        }
        targetHeading = rawTargetHeading;
        telemetry.addData("Is the target angle w/in a forward 180 degree arc of the robot", true);
        return targetHeading;
    }


    /**
     *
     * Done -- separate the field into quadrants (used for trig) the origin of the quadrants should be
     * based around the center of the hive that is being targeted. Targeted hives are based on the
     * y value of the robot (to determine the 'top' and 'bottom' hive to target) and the alliance
     *
     *
     * Done -- determine which alliance the robot is on (handled elsewhere)
     *
     * Done -- put current robot position as a point (May need separate class to hold the data)
     * Done -- determine which quadrants should be
     *  if the robot is on blue alliance, the relevant quadrants should be 1 and 4
     *  if the robot is on red alliance, the relevant quadrants should be 2 and 3
     *
     * Done -- determine all distances between the robot and  the center of the targeted hive
     * Done --  one corner point should be the coordinates of the hive
     * Done --  one corner point should be the coordinates of the robot's position
     * Done -- one corner point should be the x coordinate of the hive and the y coordinate of the robot
     *
     * Done -- retrieve the raw target angle for the robot
     *  in quadrant 1 and 2, use arcsin; opposite to theta / hypotenuse
     *  in quadrant 3 use arctan;        opposite to theta / adjacent to theta
     *  in quadrant 4 use arccos;        adjacent to theta / hypotenuse
     *
     * determine if the value of the target heading is valid
     *  the heading will be based on a 180 degree arc about the robot's heading
     *  get the robot's current heading (pose.heading or similar)
     *  add 90 to the robot's heading for the upper limit
     *  subtract 90 to the robot's heading for the lower limit
     *  normalize the value within 360 degrees using % (mod)
     *   if the value of either limit is negative, add 360 to it
     *  compare the target heading with the limits; lowerLimit < targetHeading < upperLimit
     *  if true, return true
     *  if false, break out of the method
     *  //TODO determine edge cases such as the robot trying to use the wrong arc
     *
     * convert between ticks and degrees
     *  add a method to convert from ticks to degrees
     *  add a mehod to convert from degrees to ticks
     *
     * create a method to determine a valid target heading and return the # of ticks to it
     *  get target heading
     *  determine if the heading is valid
     *  convert the target heading to ticks
     *  return ticks
     *
     * create a method to give back the upper limit angle
     *  get robot's heading
     *  return robot's heading plus 90
     *  if robot's heading + 90 > 360, subtract 360 OR use % 360
     *
     * create a method to give back the lower limit angle
     *  get robot's heading
     *  return robot's heading minus 90
     *  if robot's heading - 90 < 0, add 360 or use % -360
     */




}
