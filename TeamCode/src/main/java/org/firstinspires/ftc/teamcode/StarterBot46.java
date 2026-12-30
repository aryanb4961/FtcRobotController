package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
/*
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.hardware.bosch.BNO055IMU;
import com.qualcomm.robotcore.hardware.ColorSensor;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AxesOrder;
import org.firstinspires.ftc.robotcore.external.navigation.AxesReference; */

@TeleOp
public class StarterBot46 extends LinearOpMode {

    // Drive motors + shooter
    private DcMotor RF, LF, RB, LB, Intake;
    private DcMotorEx SH;
    CRServo LeftIntake;
    CRServo RightIntake;
    CRServo Windmill;

    double pole = .9; // speed multiplier (slow/fast mode)
    double rate = 1220;
    double MIN_RATE = 500;
    double MAX_RATE = 2800;
    boolean shooterOn = false;
    boolean intakeOn = false;
    boolean reverseDrive = false; // toggled with gamepad1.back
    boolean windmillOn = false; //toggled with gamepad1.b


    @Override
    public void runOpMode() {

        // Map motors to hardware config names
        RF = hardwareMap.dcMotor.get("RF"); // motor1 CH
        LF = hardwareMap.dcMotor.get("LF"); // motor1 EH
        RB = hardwareMap.dcMotor.get("RB"); // motor0 CH
        LB = hardwareMap.dcMotor.get("LB"); // motor0 EH
        SH = hardwareMap.get(DcMotorEx.class,"SH"); // motor2 EH
        Intake = hardwareMap.dcMotor.get("Intake"); // motor2 CH
        RightIntake=hardwareMap.get(CRServo.class,"RightIntake"); // servo0 CH
        LeftIntake=hardwareMap.get(CRServo.class,"LeftIntake"); // servo0 EH
        Windmill=hardwareMap.get(CRServo.class,"Windmill"); //servo1 CH

        //RF.setDirection(DcMotorSimple.Direction.REVERSE);
        RB.setDirection(DcMotorSimple.Direction.REVERSE);
        LF.setDirection(DcMotorSimple.Direction.REVERSE);
        LB.setDirection(DcMotorSimple.Direction.REVERSE);
        RF.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        RB.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        LF.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        LB.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        SH.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        //SH.setDirection(DcMotorSimple.Direction.REVERSE); // uncomment if it spins the wrong way
        SH.setMode(DcMotor.RunMode.RUN_USING_ENCODER);



        waitForStart();

        while (opModeIsActive()) {
            driverControl();
            //shooterControl();
            display();
        }
    }

    /*
    Controls:
    Leftstick = Forward/Backward/Left/Right
    Rightstick = Turn Left/Right
    LeftBumper = Decrease Shooting velocity by 10
    RightBumper = Increase Shooting velocity by 10
    Left Trigger = Slow driving speed
    Right Trigger = Fast driving speed
    A = Toggle shooter on/off
    B = Toggle windmill servo on/off
    X = Toggle intake on/off
    Y = One windmill Rotation
    Back = Reverse Driving (Forward↔Backward| Left↔Right)
    */

    public void driverControl() {
        // Toggle reversed driving with the Back button
        if (gamepad1.backWasPressed()) {
            reverseDrive = !reverseDrive;
        }

        double speed = -gamepad1.left_stick_y; // forward/back
        double strafe = gamepad1.left_stick_x; // left/right
        double turn = gamepad1.right_stick_x;  // rotation

        // Flip forward/back and strafe when reversed
        if (reverseDrive) {
            speed = -speed;
            strafe = -strafe;
        }
        wheelPower(speed, turn, strafe);

        if (gamepad1.left_trigger > 0) pole = .4; // slow mode
        if (gamepad1.right_trigger > 0) pole = .9; // fast mode

        if (gamepad1.rightBumperWasPressed()) {
            rate = Math.min(MAX_RATE, rate + 10);
            if (shooterOn) SH.setVelocity(rate);
        }
        if (gamepad1.leftBumperWasPressed()) {
            rate = Math.max(MIN_RATE, rate - 10);
            if (shooterOn) SH.setVelocity(rate);
        }

        // Shooter toggle (A = toggle on/off)
        if (gamepad1.aWasPressed()) {
            shooterOn = !shooterOn;
            if (shooterOn) {
                SH.setVelocity(rate);
            } else {
                SH.setVelocity(0);
            }
        }

        // Intake toggle (X = toggle on/off)
        if (gamepad1.xWasPressed()) {
            intakeOn = !intakeOn;
            if (intakeOn) {
                RightIntake.setPower(0.35);
                LeftIntake.setPower(-0.35);
                Intake.setPower(1);
            } else {
                RightIntake.setPower(0);
                LeftIntake.setPower(0);
                Intake.setPower(0);
            }
        }

        // Windmill servo toggle (B = toggle on/off)
        if (gamepad1.bWasPressed()) {
            windmillOn = !windmillOn;
            if (windmillOn) {
                Windmill.setPower(0.3);
            } else {
                Windmill.setPower(0);
            }
        }
        // One windmill Rotation
        if (gamepad1.yWasPressed()) {
            Windmill.setPower(1);
            sleep(300);
            Windmill.setPower(0);
        }
    }

    /*public void shooterEnc(double targetRPM) {
        double TICKS_PER_REV = 28;
        double targetTicksPerSecond = targetRPM * TICKS_PER_REV / 60.0;
        SH.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        SH.setVelocity(targetTicksPerSecond);
    }  */

    public void wheelPower(double speed, double turn, double strafe) {
        speed *= pole;
        turn *= pole;
        strafe *= pole;

        RF.setPower(speed - turn - strafe);
        LF.setPower(speed + turn + strafe);
        RB.setPower(speed - turn + strafe);
        LB.setPower(speed + turn - strafe);
    }

    public void display() {
        telemetry.addData("Speed", "%.2f", -gamepad1.left_stick_y);
        telemetry.addData("Strafe", "%.2f", gamepad1.left_stick_x);
        telemetry.addData("Turn", "%.2f", gamepad1.right_stick_x);
        telemetry.addData("Speed mode (pole)", pole);
        telemetry.addData("Drive direction", reverseDrive ? "REVERSED" : "NORMAL");
        telemetry.addData("Shooter", shooterOn ? "ON" : "OFF");
        telemetry.addData("Intake", intakeOn ? "ON" : "OFF");
        telemetry.addData("Windmill", windmillOn ? "ON" : "OFF");
        telemetry.addData("shooterVelocity: ", rate);
        telemetry.addData("Target", rate);
        telemetry.addData("Actual velocity", SH.getVelocity());
        telemetry.update();
    }
}

