package org.firstinspires.ftc.teamcode.robot.subsystems.shooter;

import static org.firstinspires.ftc.teamcode.robot.constants.HardwareDevices.HARDWARE_MAP;
import static org.firstinspires.ftc.teamcode.robot.constants.HardwareDevices.hoodName;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.Subsystem;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.servos.ServoEx;

import java.util.Collections;
import java.util.Set;
import java.util.function.DoubleSupplier;

public class Hood extends SubsystemBase {

    private ServoEx servo;

    private double position;
    private final FtcDashboard ftcDashboard;

    public Hood() {
        ftcDashboard = FtcDashboard.getInstance();
        servo = new ServoEx(HARDWARE_MAP, hoodName);

    }


    @Override
    public void periodic() {
        position = servo.get();
        TelemetryPacket packet = new TelemetryPacket();
        packet.put("Subsystems/Hood/Position", position);
    }

    public Command goToPosition(DoubleSupplier position) {
        final Hood hood = this;
        return new Command() {
            @Override
            public Set<Subsystem> getRequirements() {
                return Set.of(hood);
            }

            @Override
            public void execute() {
                servo.set(position.getAsDouble());
            }
        };
    }
}
