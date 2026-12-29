package org.firstinspires.ftc.teamcode.robot.subsystems.shooter;

import static org.firstinspires.ftc.teamcode.robot.constants.HardwareDevices.HARDWARE_MAP;
import static org.firstinspires.ftc.teamcode.robot.constants.HardwareDevices.RPM312_TICKS_PER_REV;
import static org.firstinspires.ftc.teamcode.robot.constants.HardwareDevices.RPM6000_TICKS_PER_REV;
import static org.firstinspires.ftc.teamcode.robot.constants.HardwareDevices.flywheel;
import static org.firstinspires.ftc.teamcode.robot.constants.HardwareDevices.turret;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.pedropathing.controllers.PIDController;
import com.qualcomm.robotcore.hardware.PIDCoefficients;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.Subsystem;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.controller.PIDFController;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;

import org.firstinspires.ftc.teamcode.util.GearRatio;

import java.util.Set;
import java.util.function.DoubleSupplier;

@Config
public class Flywheel extends SubsystemBase {
    public static PIDFCoefficients PIDF = new PIDFCoefficients(-0.005, 0, 0, -0.08);

    private final MotorEx motor;

    private final FtcDashboard ftcDashboard;

    private double surfaceSpeed = 0.0;

    private static final double wheelRadiusMeters = 0.03175;

    public Flywheel() {
        motor = new MotorEx(HARDWARE_MAP, flywheel.motorName, flywheel.goBILDA);
        motor.setInverted(true);
        ftcDashboard = FtcDashboard.getInstance();
    }

    public double getCurrentSurfaceSpeed() {
        return surfaceSpeed;
    }

    @Override
    public void periodic() {
        surfaceSpeed = ((motor.getVelocity() / RPM6000_TICKS_PER_REV) * 2 * Math.PI) * wheelRadiusMeters;
        TelemetryPacket packet = new TelemetryPacket();
        packet.put("Subsystems/Flywheel/Surface Speed (Meters per Second)", surfaceSpeed);
        ftcDashboard.sendTelemetryPacket(packet);
    }

    public Command pidToTarget(DoubleSupplier targetSpeed) {
        final Flywheel flywheel = this;
        return new Command() {
            @Override
            public Set<Subsystem> getRequirements() {
                return Set.of(flywheel);
            }

            @Override
            public void execute() {
                PIDFController pidfController = new PIDFController(PIDF.p, PIDF.i, PIDF.d, PIDF.f);
                TelemetryPacket packet = new TelemetryPacket();

                packet.put("Subsystems/Flywheel/Target Speed (m/s)", targetSpeed.getAsDouble());

                ftcDashboard.sendTelemetryPacket(packet);
                motor.set(pidfController.calculate(getCurrentSurfaceSpeed(), targetSpeed.getAsDouble()));
            }

            @Override
            public void end(boolean interrupted){
                motor.set(0);
            }
        };
    }
}
