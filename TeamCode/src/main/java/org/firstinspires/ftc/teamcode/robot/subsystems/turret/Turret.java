package org.firstinspires.ftc.teamcode.robot.subsystems.turret;

import static org.firstinspires.ftc.teamcode.robot.constants.HardwareDevices.HARDWARE_MAP;
import static org.firstinspires.ftc.teamcode.robot.constants.HardwareDevices.RPM312_TICKS_PER_REV;
import static org.firstinspires.ftc.teamcode.robot.constants.HardwareDevices.turret;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.pedropathing.controllers.PIDController;
import com.qualcomm.robotcore.hardware.PIDCoefficients;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.Subsystem;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;

import org.firstinspires.ftc.teamcode.robot.subsystems.drive.Drive;
import org.firstinspires.ftc.teamcode.util.GearRatio;

import java.util.Collections;
import java.util.Set;
import java.util.function.DoubleSupplier;

@Config
public class Turret extends SubsystemBase {
    public static PIDCoefficients PID = new PIDCoefficients(0, 0, 0);

    private static final GearRatio motorToMechanism = new GearRatio().gear(64).gear(176).axle();
    private final MotorEx motor;

    private final FtcDashboard ftcDashboard;

    private double currentHeading = 0.0;
    private double headingOffset = 0.0;

    public Turret() {
        motor = new MotorEx(HARDWARE_MAP, turret.motorName, turret.goBILDA);
        ftcDashboard = FtcDashboard.getInstance();
    }

    private void resetAngle() {
        headingOffset -= currentHeading;
        currentHeading = 0.0;
    }

    public double getCurrentHeading() {
        return currentHeading;
    }

    @Override
    public void periodic() {
        currentHeading = ((motor.getCurrentPosition() / RPM312_TICKS_PER_REV) * (2 * Math.PI) / motorToMechanism.reductionUnsigned()) + headingOffset;
        TelemetryPacket packet = new TelemetryPacket();
        packet.put("Subsystems/Turret/Current Heading (Rads)", currentHeading);
        ftcDashboard.sendTelemetryPacket(packet);
    }

    public Command pidToTarget(DoubleSupplier targetHeading) {
        final Turret turret = this;
        return new Command() {
            @Override
            public Set<Subsystem> getRequirements() {
                return Set.of(turret);
            }

            @Override
            public void execute() {
                PIDController pidController = new PIDController(PID.p, PID.i, PID.d);
                double error = targetHeading.getAsDouble() - getCurrentHeading();
                while (error > Math.PI) error -= 2 * Math.PI;
                while (error < -Math.PI) error += 2 * Math.PI;

                TelemetryPacket packet = new TelemetryPacket();

                packet.put("Subsystems/Turret/Target Heading (rads)", targetHeading.getAsDouble());

                ftcDashboard.sendTelemetryPacket(packet);

                motor.set(pidController.calculate(targetHeading.getAsDouble(), error));
            }
        };
    }

    public Command resetTurretAngle() {
        return new InstantCommand(this::resetAngle);
    }

    public Command rotate(DoubleSupplier power) {
        final Turret turret = this;
        return new Command() {
            @Override
            public Set<Subsystem> getRequirements() {
                return Set.of(turret);
            }

            @Override
            public void execute() {
                motor.set(power.getAsDouble());
            }

            @Override
            public boolean isFinished() {
                return false;
            }
        };
    }
}
