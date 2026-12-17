package org.firstinspires.ftc.teamcode.autonomous;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
@Autonomous
public class RedTopLoading extends OpMode {
    DcMotor fl;
    DcMotor bl;
    DcMotor fr;
    DcMotor br;
    DcMotor intake;
    CRServo leftIntake;
    CRServo rightIntake;
    DcMotor flywheel;
    DcMotor transferMotor;
    double flywheelPower = 0.6;
    double transferMotorPower=0.5;
    Servo hood;
    double hoodPosition = 0;
    DcMotor turretMotor; //Rotation
    DcMotor loadingMotor;
    double loaderPower = 0.5;
    Follower follower;

    PoseFactory p = PoseFactory.degrees();
    Pose startPose = p.of( 59,8.5,90);
    Pose endPose = p.of(10.33, 93, 90);
    Pose controlPose = p.of(15.84, 26.36, 90);
    @Override
    public void init() {
        fl = hardwareMap.get(DcMotor.class,"frontLeft");
        fr = hardwareMap.get(DcMotor.class,"frontRight");
        bl = hardwareMap.get(DcMotor.class,"backLeft");
        br = hardwareMap.get(DcMotor.class,"backRight");
        intake = hardwareMap.get(DcMotor.class, "topRoller");
        loadingMotor = hardwareMap.get(DcMotor.class, "transferMotor");
        leftIntake = hardwareMap.get(CRServo.class, "leftRoller");
        rightIntake = hardwareMap.get(CRServo.class, "rightRoller");
        flywheel = hardwareMap.get(DcMotor.class, "flyWheelRoller");
        transferMotor = hardwareMap.get(DcMotor.class, "transferMotor");
        hood = hardwareMap.get(Servo.class, "hood");
        turretMotor = hardwareMap.get(DcMotor.class, "turretHorizontalRotationMotor");

        fl.setDirection(DcMotorSimple.Direction.FORWARD);
        fr.setDirection(DcMotorSimple.Direction.FORWARD);
        bl.setDirection(DcMotorSimple.Direction.FORWARD);
        br.setDirection(DcMotorSimple.Direction.REVERSE);
        intake.setDirection(DcMotorSimple.Direction.FORWARD);
        leftIntake.setDirection(DcMotorSimple.Direction.REVERSE);
        rightIntake.setDirection(DcMotorSimple.Direction.FORWARD);
        flywheel.setDirection(DcMotorSimple.Direction.FORWARD);
        transferMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        turretMotor.setDirection(DcMotor.Direction.FORWARD);
        loadingMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        Scheduler.reset();
        follower = Constants.createFollower(hardwareMap);
        follower.setPose(startPose);
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();
    }

    private Command autoRoutine() {
        return sequential(

                Command.build().setStart(() -> {
                    flywheelPower = 0.6;
                    transferMotorPower = 0.75;
                    //hood.setPosition(hoodPosition); //TODO set the position variable to what is necessary for the distance
                    flywheel.setPower(flywheelPower);
                    transferMotor.setPower(transferMotorPower);

                    //TODO figure out what is necessary for the launch of pollen in the loading mechanism
                    loadingMotor.setPower(loaderPower);

                }),
                waitMs(8000), //TODO put in a reaonsable amount of time because Laedon is mean
                Command.build().setStart(() -> {
                    flywheel.setPower(0);
                    loadingMotor.setPower(0);
                }),

                follow(follower, park())
        );
    }
    private Path park() {
        return curve(startPose, controlPose, endPose).linear(startPose, endPose);
    }
}

