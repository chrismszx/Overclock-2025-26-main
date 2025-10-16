package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp
public class codigoAtual extends LinearOpMode {

    private DcMotor backLeft;
    private DcMotor backRight;
    private DcMotor frontLeft;
    private DcMotor frontRight;
    private DcMotor flywheel;
    private CRServo servo;
    private DcMotor coreHex;

    private static final int shotVelocity = 1300;

    private static final String TELEOP = "TELEOP";
    private static final String AUTO_BLUE = "AUTO BLUE";
    private static final String AUTO_RED = " AUTO RED";
    private String operationSelected = TELEOP;
    private ElapsedTime autoLaunchTimer = new ElapsedTime();
    private ElapsedTime autoDriveTimer = new ElapsedTime();
    private static final String TeleOp = "TELEOP";
    private static final String Auto_Blue = "AUTO BLUE";
    private static final String Auto_Red = " AUTO RED";
    private String operationSelected = TeleOp;

    List<AprilTagDetection> myAprilTagDetections;
    AprilTagDetection myAprilTagDetection;
    AprilTagProcessor myAprilTagProcessor;

    @Override
    public void runOpMode() {
        // 1o CLICK NO BOTÃO DE START

        // RECONHECENDO PEÇAS:
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        backRight = hardwareMap.get(DcMotor.class, "backRight");
        flywheel = hardwareMap.get(DcMotor.class, "flywheel");
        coreHex = hardwareMap.get(DcMotor.class, "coreHex");
        servo = hardwareMap.get(CRServo.class, "servo");

        // AJUSTES MOTORES BASE
        frontLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontLeft.setDirection(DcMotor.Direction.FORWARD);

        backLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeft.setDirection(DcMotor.Direction.FORWARD);

        backRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backRight.setDirection(DcMotor.Direction.FORWARD);

        frontRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRight.setDirection(DcMotor.Direction.FORWARD);

        // AJUSTES FLYWHEEL, COREHEX E SERVO
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheel.setDirection(DcMotor.Direction.FORWARD);
        coreHex.setDirection(DcMotor.Direction.FORWARD);
        servo.setPower(0);

        initAprilTag();
        waitForStart(); // AGUARDA O SEGUNDO CLICK NO BOTÃO DE START

        // LOOP PRINCIPAL, RODA TUDO
        while (opModeInInit()) {
            if (state == TeleOp) {
                TELEOP();
            } else if (state == Auto_Blue) {
                doAutoBlue();
            } else {
                doAutoRed();
            }
            TELEMETRY();
            telemetry.update();
        }
    }

    private String selectOperation(String state, boolean cycleNext = false) {
        telemetry.addLine("Você está no modo de seleção.")
        telemetry.addLine("Aperte o botão PS para alternar entre os modos.");
        if (gamepad1.psPressed) {
            if (state.equals(TeleOp)) {
                state = Auto_Blue;
                telemetry.addData("SELEÇÃO ATUAL: ", state);
                wait(1000);
            } else if (state.equals(Auto_Blue)) {
                state = Auto_Red;
                telemetry.addData("SELEÇÃO ATUAL: ", state);
                wait(1000);
            } else if (state.equals(Auto_Red)) {
                state = TeleOp;
                telemetry.addData("SELEÇÃO ATUAL: ", state);
                wait(1000);
            }
        }
        if (state != TELEOP) {
            if (state.equals(AUTO_BLUE)) {
                telemetry.addLine("# VOCÊ EXECUTARÁ O AUTONÔMO AZUL");
            } else {
                telemetry.addLine("# VOCÊ EXECUTARÁ O AUTONÔMO VERMELHO");
            }
        }
        telemetry.addLine("Aperte START para iniciar seu programa.");
        return state;
    }

    private void TELEOP() {
        MECANUM_DRIVE();
        MACRO_APRILTAG_MOVEMENT();
    }

    // CÓDIGO DAS RODAS
    private void MECANUM_DRIVE() {
        float forward;
        float backward;
        float turn;
        float strafe;
        float leftFrontPower;
        float rightFrontPower;
        float leftBackPower;
        float rightBackPower;

        forward = gamepad1.left_trigger;
        backward = gamepad1.right_trigger - gamepad1.left_trigger;
        turn = gamepad1.left_stick_x;
        strafe = gamepad1.right_stick_x;
        leftFrontPower = (backward - strafe) - turn;
        rightFrontPower = backward + strafe + turn;
        leftBackPower = (backward + strafe) - turn;
        rightBackPower = (backward - strafe) + turn;
        frontLeft.setPower(leftFrontPower);
        frontRight.setPower(rightFrontPower);
        backLeft.setPower(leftBackPower);
        backRight.setPower(rightBackPower);
    }

    // BUILDER APRILTAG(INICIALIZADOR)
    private void initAprilTag() {
        AprilTagProcessor.Builder myAprilTagProcessorBuilder = new AprilTagProcessor.Builder();
        VisionPortal.Builder myVisionPortalBuilder;
        boolean USE_WEBCAM;
        VisionPortal myVisionPortal = new VisionPortal.Builder();
        myAprilTagProcessor = myAprilTagProcessorBuilder.build();

        if (USE_WEBCAM) {
            myVisionPortalBuilder.setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"));
        } else {
            myVisionPortalBuilder.setCamera(BuiltinCameraDirection.BACK);
        }
        myVisionPortalBuilder.addProcessor(myAprilTagProcessor);
        myVisionPortal = myVisionPortalBuilder.build();
    }

    // TESTES DE MACRO MOVIMENTO UTILIZANDO APRILTAG
    private void MACRO_APRILTAG_MOVEMENT() {
        myAprilTagDetections = myAprilTagProcessor.getDetections();
        if (myAprilTagDetection.metadata != null) {
            if (myAprilTagDetection.ftcPose.y > 100 && gamepad1.a) {
                backLeft.setPower(1);
                backRight.setPower(1);
                frontLeft.setPower(1);
                frontRight.setPower(1);
            } else {
                backLeft.setPower(0);
                backRight.setPower(0);
                frontLeft.setPower(0);
                frontRight.setPower(0);
            }
        }
    }

    // TELEMETRIA
    // ATUALMENTE -> DADOS DOS MOTORES E REFERENCIAL POR APRILTAGS
    // OBJETIVO -> VALORES DE ODOMETRIA TAMBÉM
    public void TELEMETRY() {
        // TELEMETRIA APRILTAGS
        telemetry.addData("# AprilTags Detected", JavaUtil.listLength(myAprilTagDetections));
        telemetry.addLine("");
            while (myAprilTagDetection.metadata != null) {
                telemetry.addLine("==== (ID " + myAprilTagDetection.id + ") " + myAprilTagDetection.metadata.name);
                telemetry.addLine("XYZ " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.x, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.y, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.z, 6, 1) + "  (inch)");
                telemetry.addLine("PRY " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.pitch, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.roll, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.yaw, 6, 1) + "  (deg)");                    telemetry.addLine("RBE " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.range, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.bearing, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.elevation, 6, 1) + "  (inch, deg, deg)");
            } 
            while (myAprilTagDetection.metadata == null) {
                telemetry.addLine("==== (ID " + myAprilTagDetection.id + ") Unknown");
                telemetry.addLine("Center " + JavaUtil.formatNumber(myAprilTagDetection.center.x, 6, 0) + "" + JavaUtil.formatNumber(myAprilTagDetection.center.y, 6, 0) + " (pixels)");
            }

            // REFERÊNCIA \/
            telemetry.addLine("");
            telemetry.addLine("key:");
            telemetry.addLine("XYZ = X (Right), Y (Forward), Z (Up) dist.");
            telemetry.addLine("PRY = Pitch, Roll & Yaw (XYZ Rotation)");
            telemetry.addLine("RBE = Range, Bearing & Elevation");
            telemetry.update();

            // MOTORES \/
            telemetry.addData("Back Right Wheel Velocity", ((DcMotorEx) backRight).getVelocity());
            telemetry.addData("Back Right Motor Power", backRight.getPower());

            telemetry.addData("Back Left Wheel Velocity", ((DcMotorEx) backLeft).getVelocity());
            telemetry.addData("Back Left Motor Power", backLeft.getPower());

            telemetry.addData("Front Right Wheel Velocity", ((DcMotorEx) frontRight).getVelocity());
            telemetry.addData("Front Right Motor Power", frontRight.getPower());

            telemetry.addData("Front Left Wheel Velocity", ((DcMotorEx) backLeft).getVelocity());
            telemetry.addData("Front Left Motor Power", backLeft.getPower());

            telemetry.addData("Flywheel Velocity", ((DcMotorEx) flywheel).getVelocity());
            telemetry.addData("Flywheel Power", flywheel.getPower());

            telemetry.update();
        }

        // AUTO - APENAS TESTE DE SELEÇÃO

        public void doAutoBlue {
            state = TeleOp;
        }
        public void doAutoRed {
            state = TeleOp;
        }
    }

