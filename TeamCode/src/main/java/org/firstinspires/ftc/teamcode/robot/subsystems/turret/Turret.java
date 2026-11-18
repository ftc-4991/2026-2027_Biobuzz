package org.firstinspires.ftc.teamcode.robot.subsystems.turret;

import static org.firstinspires.ftc.teamcode.robot.constants.HardwareDevices.HARDWARE_MAP;
import static org.firstinspires.ftc.teamcode.robot.constants.HardwareDevices.RPM312_TICKS_PER_REV;
import static org.firstinspires.ftc.teamcode.robot.constants.HardwareDevices.turret;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.qualcomm.robotcore.hardware.PIDCoefficients;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;

import org.firstinspires.ftc.teamcode.util.GearRatio;

@Config
public class Turret extends SubsystemBase {
    public static PIDCoefficients pidCoefficients = new PIDCoefficients(0, 0, 0);

    private static final GearRatio motorToMechanism = new GearRatio().gear(64).gear(176).axle();
    private final MotorEx motor;

    private final FtcDashboard ftcDashboard;

    private double currentHeading;
    private double headingOffset;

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
        currentHeading = (motor.getCurrentPosition() / RPM312_TICKS_PER_REV) * (2 * Math.PI) * motorToMechanism.reductionUnsigned();
        TelemetryPacket packet = new TelemetryPacket();
        packet.put("Subsystems/Turret/Current Heading (Rads)", currentHeading);
        ftcDashboard.sendTelemetryPacket(packet);
    }
}
