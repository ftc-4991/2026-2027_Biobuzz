package org.firstinspires.ftc.teamcode.robot.subsystems.shooter;

import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.Commands;
import com.seattlesolvers.solverslib.geometry.Pose2d;
import com.seattlesolvers.solverslib.geometry.Translation2d;

import java.util.function.Supplier;

public class Shooter {
    private final Flywheel flywheel;
    private final Turret turret;
    private final Hood hood;

    public Shooter(Flywheel flywheel, Turret turret, Hood hood) {
        this.flywheel = flywheel;
        this.turret = turret;
        this.hood = hood;
    }

    public Command aimAtTarget(Supplier<Translation2d> target, Supplier<Pose2d> currentPos) {
        return Commands.parallel(
                turret.pidToTarget(() -> {
                    Translation2d turretPos = turretCenterOffset.rotateBy(currentPos.get().getRotation()).plus(currentPos.get().getTranslation());
                    Translation2d turretToTarget = target.get().minus(turretPos);
                    double targetGlobalTurretHeading = Math.atan2(turretToTarget.getY(), turretToTarget.getX());
                    return -(currentPos.get().getHeading() - targetGlobalTurretHeading);
                })
        );
    }


    private static final Translation2d turretCenterOffset = new Translation2d(-84/1000, 0.0);

}