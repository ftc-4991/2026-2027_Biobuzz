package org.firstinspires.ftc.teamcode.robot;

import static org.firstinspires.ftc.teamcode.robot.constants.HardwareDevices.gamepadOne;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.seattlesolvers.solverslib.command.CommandScheduler;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;
import com.seattlesolvers.solverslib.geometry.Pose2d;
import com.seattlesolvers.solverslib.geometry.Translation2d;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.robot.subsystems.drive.Drive;
import org.firstinspires.ftc.teamcode.robot.subsystems.drive.Pinpoint;
import org.firstinspires.ftc.teamcode.robot.subsystems.shooter.Flywheel;
import org.firstinspires.ftc.teamcode.robot.subsystems.shooter.Hood;
import org.firstinspires.ftc.teamcode.robot.subsystems.shooter.Shooter;
import org.firstinspires.ftc.teamcode.robot.subsystems.shooter.Turret;

@Config
public class Robot extends com.seattlesolvers.solverslib.command.Robot {
    //Subsystems go here
    public static double targetFlywheelSpeed = 8.0;
    private final FtcDashboard ftcDashboard;
    private final Drive drive;

    private final Shooter shooter;
    private final Turret turret;
    private final Flywheel flywheel;
    private final Pinpoint pinpoint;
    private final Hood hood;

    public enum OpModeType {
        TELEOP, AUTO
    }

    public Robot(OpModeType type) {
        //Initialize subsystems
        ftcDashboard = FtcDashboard.getInstance();
        drive = new Drive();
        turret = new Turret();
        flywheel = new Flywheel();
        pinpoint = new Pinpoint();
        hood = new Hood();

        shooter = new Shooter(flywheel, turret, hood);

        //Register subsystems
        register(
                drive,
                turret,
                flywheel,
                pinpoint,
                hood
        );

        initAll();
        if (type == OpModeType.TELEOP) {
            initTele();
        } else {
            initAuto();
        }
    }

    public void initTele() {
        CommandScheduler.getInstance().setDefaultCommand(
                drive,
                drive.drive(
                        () -> gamepadOne.getLeftX(),
                        () -> gamepadOne.getLeftY(),
                        () -> {
                            return gamepadOne.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER) - gamepadOne.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER);
                        },
                        () -> !gamepadOne.getButton(GamepadKeys.Button.Y)
                )
        );
        CommandScheduler.getInstance().setDefaultCommand(
                turret,
                turret.rotate(
                        () -> gamepadOne.getRightX() * 0.50
                )
        );
        gamepadOne.getGamepadButton(GamepadKeys.Button.LEFT_STICK_BUTTON).whenPressed(turret.resetTurretAngle());
        gamepadOne.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whileHeld(flywheel.pidToTarget(() -> targetFlywheelSpeed));
        gamepadOne.getGamepadButton(GamepadKeys.Button.DPAD_UP).whileHeld(hood.goToPosition(()-> 1.0));
        gamepadOne.getGamepadButton(GamepadKeys.Button.DPAD_DOWN).whileHeld(hood.goToPosition(()-> 0));
        gamepadOne.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whileHeld(shooter.aimAtTarget(() -> new Translation2d(0, 0), RobotState.getInstance()::getEstimatedGlobalPose));
//        CommandScheduler.getInstance().setDefaultCommand(drive, drive.pidToTarget(()-> 0.0));
    }

    public void initAuto() {
        CommandScheduler.getInstance().schedule(new SequentialCommandGroup(

        ));
    }

    public void initAll() {
        Pose2d startPose = new Pose2d(0,0,0);
        pinpoint.configurePinpoint();
        pinpoint.resetPose(startPose);
        RobotState.getInstance().resetPose(startPose);
    }

    public void loopAll() {
        TelemetryPacket packet = new TelemetryPacket();

        Pose2d pose = RobotState.getInstance().getEstimatedGlobalPose();

        packet.put("x", pose.getX()/ DistanceUnit.mPerInch);
        packet.put("y", pose.getY()/DistanceUnit.mPerInch);
        packet.put("heading (deg)", pose.getRotation().getAngle(AngleUnit.DEGREES));

        ftcDashboard.sendTelemetryPacket(packet);
    }
}
