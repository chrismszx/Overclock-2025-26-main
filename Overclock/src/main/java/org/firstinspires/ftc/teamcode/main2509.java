package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.JavaUtil;
import org.firstinspires.ftc.robotcore.external.hardware.camera.BuiltinCameraDirection;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

@TeleOp
public class main2509 extends LinearOpMode {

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
    boolean runningAuto;
    boolean teamSelected = false;
    boolean teleOpRunning = false;
    String team = "";

    List<AprilTagDetection> myAprilTagDetections;
    AprilTagDetection myAprilTagDetection;
    AprilTagProcessor myAprilTagProcessor;

    private VisionPortal myVisionPortal;

    // RECONHECIMENTO DE PADRÃO DE CORES(AprilTag)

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

        teamStartUp();
        initAprilTag();
        waitForStart(); // AGUARDA O SEGUNDO CLICK NO BOTÃO DE START

        // LOOP PRINCIPAL, RODA TUDO
        while (opModeIsActive()) {
            if (!runningAuto && teleOpRunning == true) {
                teleOp();
            }
            Telemetry();
            telemetry.update();
        }
    }

    private void teamStartUp() {
        telemetry.addLine("Você está no modo de seleção de times.");
        telemetry.addLine("Aperte o botão PS para alternar entre os modos.");
        while (!teamSelected) {
            if (gamepad1.psWasPressed()) {
                if (team.equals("")) {
                    team = "blue";
                    telemetry.addData("SELEÇÃO ATUAL: ", team);
                    sleep(1000);
                    telemetry.addLine("Deseja confirmar a seleção?");
                    telemetry.addLine("Pressione A para confirmar e B para continuar.");
                    if (gamepad1.a) {
                        telemetry.addLine("# VOCÊ ESTÁ JOGANDO COM O TIME AZUL.");
                        teamSelected = true;
                    } else if(gamepad1.b) {
                        telemetry.clearAll();
                        telemetry.addLine("Aperte o botão PS para continuar à alternar entre os modos.");
                        if (team.equals("blue")) {
                            team = "red";
                            telemetry.addData("SELEÇÃO ATUAL: ", team);
                            sleep(1000);
                            telemetry.addLine("Deseja confirmar a seleção?");
                            telemetry.addLine("Pressione A para confirmar e B para continuar.");
                            if (gamepad1.a) {
                                    telemetry.addLine("# VOCÊ ESTÁ JOGANDO COM O TIME VERMELHO.");
                                    teamSelected = true;
                                } else if(gamepad1.b) {
                                    telemetry.addLine("Aperte o botão PS para continuar à alternar entre os modos.");
                                    if (team.equals("red")) {
                                        team = "";
                                        telemetry.addLine("VOCÊ NÃO SELECIONOU UM TIME.");
                                        sleep(1000);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

    private void Auto() {
        if (teamSelected == true) {
            telemetry.clearAll();
            telemetry.addLine("Você deseja executar o autonômo?.");
            telemetry.addLine("Aperte o botão A para sim e B para não.");
            if (gamepad1.a) {
                if (team.equals("blue")) {
                    telemetry.addLine("Você executa o autonômo e será do time azul.");
                    telemetry.addLine("Pressione A para confirmar e B para voltar à seleção.");
                    if(gamepad1.b) {
                        waitForStart();
                        doAutoBlue();
                    } else if(gamepad1.b) {
                        telemetry.clearAll();
                        teleOpRunning = true;
                    }
                } else {
                    telemetry.addLine("Você executa o autonômo vermelho.");
                    telemetry.addLine("Pressione A para confirmar e B para voltar à seleção.");
                    if(gamepad1.a) {
                        waitForStart();
                        doAutoRed();
                    } else if(gamepad1.b) {
                        telemetry.clearAll();
                        teleOpRunning = true;
                    }
                }
            }
            telemetry.addLine("Aperte START para iniciar seu programa.");
        }
    }

    private void teleOp() {
        boolean teleOpRunning = true;
        telemetry.addLine("Pressione o botão PS para iniciar o TeleOp.");
        if (gamepad1.psWasPressed()) {
            while (teleOpRunning) {
                MecanumDrive();
                MacroAlign();
            }
        }
    }

    // CÓDIGO DAS RODAS
    private void MecanumDrive() {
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
        boolean USE_WEBCAM = true;
        VisionPortal.Builder myVisionPortalBuilder = new VisionPortal.Builder();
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
    private void MacroAlign() {
        myAprilTagDetections = myAprilTagProcessor.getDetections();
        if (myAprilTagDetection.metadata != null && myAprilTagDetection.id == 20 && team == "blue" && gamepad1.a) {
            if (myAprilTagDetection.ftcPose.y > 100) {
                backLeft.setPower(1);
                backRight.setPower(1);
                frontLeft.setPower(1);
                frontRight.setPower(1);
            } else if (myAprilTagDetection.ftcPose.y < 0) {
                backLeft.setPower(-1);
                backRight.setPower(-1);
                frontLeft.setPower(-1);
                frontRight.setPower(-1);
            }
        } else if (myAprilTagDetection.metadata != null && myAprilTagDetection.id == 24 && team == "red" && gamepad1.a) {
            if (myAprilTagDetection.ftcPose.y > 100) {
                backLeft.setPower(1);
                backRight.setPower(1);
                frontLeft.setPower(1);
                frontRight.setPower(1);
            } else if (myAprilTagDetection.ftcPose.y < 0) {
                backLeft.setPower(-1);
                backRight.setPower(-1);
                frontLeft.setPower(-1);
                frontRight.setPower(-1);
            }
        } else {
            backLeft.setPower(0);
            backRight.setPower(0);
            frontLeft.setPower(0);
            frontRight.setPower(0);
        }
    }

    // TELEMETRIA
    // ATUALMENTE -> DADOS DOS MOTORES E REFERENCIAL POR APRILTAGS
    // OBJETIVO -> VALORES DE ODOMETRIA TAMBÉM
    public void Telemetry() {
        // TELEMETRIA APRILTAGS
        String colorOrder = "";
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

    public void doAutoBlue() {
        runningAuto = true;
        // AUTO AQUI.
        teleOp();
        teleOpRunning = true;
        runningAuto = false;
    }
    public void doAutoRed() {
        runningAuto = true;
        // AUTO AQUI.
        teleOp();
        teleOpRunning = true;
        runningAuto = false;
    }
}


