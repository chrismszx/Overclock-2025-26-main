package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.JavaUtil;
import org.firstinspires.ftc.robotcore.external.hardware.camera.BuiltinCameraDirection;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

@TeleOp(name = "shooter1110")
public class shooter1110 extends LinearOpMode {

  private DcMotor shooter;
  private CRServo servo;
  private Servo ballLifter;
  private DcMotor frontRight;
  private DcMotor backRight;
  private DcMotor frontLeft;
  private DcMotor backLeft;
  private DcMotor chargeSystem1;
  private String operationSelected = "TELEOP";
  private static final int shotVelocity = 1300;
  private ElapsedTime autoLaunchTimer = new ElapsedTime();
  private ElapsedTime autoDriveTimer = new ElapsedTime();
  boolean runningAuto = false;
  boolean teleOpRunning = false;
  boolean autoSelectionStarted = false;
  boolean buttonPressed = false;
  boolean auto = false;
  float launchSpeed = 1;
  double pressTime = 0;
  double rechargeTime = 0;
  double motorPower = 1;
  double up = 0.5;
  double down = 0.2;

  String team = "";
  List<AprilTagDetection> myAprilTagDetections;
  AprilTagDetection myAprilTagDetection;
  AprilTagProcessor myAprilTagProcessor;
  private VisionPortal visionPortal;

  @Override
  public void runOpMode() {
    shooter = hardwareMap.get(DcMotor.class, "shooter");
    servo = hardwareMap.get(CRServo.class, "servo");
    frontRight = hardwareMap.get(DcMotor.class, "frontRight");
    backRight = hardwareMap.get(DcMotor.class, "backRight");
    frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
    backLeft = hardwareMap.get(DcMotor.class, "backLeft");
    chargeSystem1 = hardwareMap.get(DcMotor.class, "chargeSystem1");
    ballLifter = hardwareMap.get(Servo.class, "ballLifter");
    InitalSetup();
    InitAprilTag();

    while (!isStarted() && !isStopRequested()) {
      teamSelection();
      if (!team.equals("")) {
        try {
          Auto();
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      }
      telemetry.update();
      idle();
    }
    waitForStart();

    if (opModeIsActive()) {
      resetRuntime();
      while (opModeIsActive()) {
        if (auto) {
          if (team.equals("red")) {
            doAutoRed();
          } else if (team.equals("blue")) {
            doAutoBlue();
          }
        } else {
          TeleOp();
        }
      }
    }
  }

  private void TeleOp() {
    teleOpRunning = true;
    while (teleOpRunning && opModeIsActive()) {
      Intake();
      MecanumDrive();
      Shooter();
      BallLift();
    }
  }

  private void Shooter() {

    motorPower = myAprilTagDetection.ftcPose.y/100;
    telemetry.addData("motorPower:", motorPower);
    telemetry.update();

    if (gamepad2.dpad_up) {
      motorPower = gamepad2.right_trigger;
    }

    if (gamepad2.xWasReleased()) {
      shooter.setPower(0);
      pressTime = 0;
      buttonPressed = false;
      rechargeTime = 0;
      return;
    }

    if (gamepad2.x) {
      if (!buttonPressed) {
        pressTime = getRuntime();
        rechargeTime = 0;
        buttonPressed = true;
      }

      shooter.setPower(motorPower);

      if (rechargeTime == 0 && getRuntime() - pressTime >= 3) {
        ballLifter.setPosition(up);
        rechargeTime = getRuntime();
      }

      if (rechargeTime != 0) {
        double sinceRechargeTime = getRuntime() - rechargeTime;

        if (sinceRechargeTime >= 0.5 && sinceRechargeTime <= 3) {
          servo.setPower(1);
          ballLifter.setPosition(down);
        } else if (sinceRechargeTime > 1.5) {
          servo.setPower(0);
          ballLifter.setPosition(down);
          rechargeTime = 0;
        } else {
          servo.setPower(0);
        }
      } else {
        servo.setPower(0);
      }
    } else {
      shooter.setPower(0);
      pressTime = 0;
      buttonPressed = false;
      rechargeTime = 0;
    }
  }

  private void teamSelection() {
    if (team == "") {
      telemetry.addLine("Aperte A para selecionar o time azul e B para selecionar o vermelho.");
      if (gamepad1.a) {
        telemetry.clearAll();
        team = "blue";
        telemetry.addLine("Você selecionou o time: azul.");
      } else if (gamepad1.b) {
        try {
          Auto();
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
        telemetry.clearAll();
        team = "red";
        telemetry.addLine("Você selecionou o time: vermelho.");
      }
    }
  }

  private void Auto() throws InterruptedException {
    if(!team.equals("") && !autoSelectionStarted) {
      telemetry.clearAll();
      telemetry.addLine("Você deseja executar o autonômo?.");
      telemetry.addLine("Aperte o botão A para sim e B para não.");
      telemetry.update();
      Thread.sleep(250);
      if (gamepad1.a) {
        if (team.equals("blue")) {
          telemetry.addLine("Você executará o autônomo azul.");
          telemetry.addLine("");
          telemetry.addLine("Aperte START para iniciar o programa.");
          autoSelectionStarted = true;
          auto = true;
        } else if (team.equals("red")) {
          telemetry.addLine("Você executará o autônomo vermelho.");
          telemetry.addLine("");
          telemetry.addLine("Aperte START para iniciar o programa.");
          autoSelectionStarted = true;
          auto = true;
        }
      } else if (gamepad1.b) {
        telemetry.addLine("Aperte START para iniciar o programa.");
      }
    }
  }

  private void Intake() {
    if (!gamepad2.x) {
      if (gamepad2.a) {
        servo.setPower(1);
      } else if (gamepad2.y) {
        servo.setPower(-1);
      } else {
        servo.setPower(0);
      }
    }
  }

  private void InitAprilTag() {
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
    myVisionPortalBuilder.enableLiveView(false);
    visionPortal = myVisionPortalBuilder.build();
  }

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
      telemetry.addLine("PRY " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.pitch, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.roll, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.yaw, 6, 1) + "  (deg)");
      telemetry.addLine("RBE " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.range, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.bearing, 6, 1) + " " + JavaUtil.formatNumber(myAprilTagDetection.ftcPose.elevation, 6, 1) + "  (inch, deg, deg)");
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

    telemetry.update();
  }
  private void InitalSetup() {
    frontRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    frontRight.setDirection(DcMotor.Direction.REVERSE);
    backRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    backRight.setDirection(DcMotor.Direction.REVERSE);
    frontLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    frontLeft.setDirection(DcMotor.Direction.REVERSE);
    backLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    backLeft.setDirection(DcMotor.Direction.FORWARD);
    servo.setDirection(CRServo.Direction.REVERSE);
    ballLifter.setDirection(Servo.Direction.FORWARD);
    chargeSystem1.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    chargeSystem1.setDirection(DcMotor.Direction.FORWARD);
    shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    shooter.setDirection(DcMotor.Direction.FORWARD);
  }

  private void MecanumDrive() {
    float forward;
    float backward;
    float turn;
    float strafe;
    float leftFrontPower;
    float rightFrontPower;
    float leftBackPower;
    float rightBackPower;

    // Determining movement based on gamepad inputs
    forward = gamepad1.left_trigger;
    backward = gamepad1.right_trigger - gamepad1.left_trigger;
    turn = gamepad1.left_stick_x;
    strafe = gamepad1.right_stick_x;
    leftFrontPower = backward + strafe + turn;
    rightFrontPower = (backward - strafe) - turn;
    leftBackPower = (backward - strafe) + turn;
    rightBackPower = (backward + strafe) - turn;
    // setting motor power
    frontLeft.setPower(leftFrontPower);
    frontRight.setPower(rightFrontPower);
    backLeft.setPower(leftBackPower);
    backRight.setPower(rightBackPower);
  }

  public void BallLift() {
    // NÃO MODOFICAR OS VALORES NESTA ÁREA, RISCO DE QUEBRA DA ALAVANCA
    if (gamepad2.dpad_right) {
      ballLifter.setPosition(0.5);
    } else if (gamepad2.dpad_left) {
      ballLifter.setPosition(0.2);
    } else if(!buttonPressed) {
      ballLifter.setPosition(0.2);
    }
  }

  private void ShootAuto(int runTimes) {
    double autoShootTime = getRuntime();
    double rechargeTime = 0;
    boolean autoShooting = true;
    shooter.setPower(1);

    while (runTimes > 0) {
      if (getRuntime() - autoShootTime >= 2) {
        ballLifter.setPosition(0.5);
        rechargeTime = getRuntime();
      } else if (getRuntime() - rechargeTime >= 0.5) {
        ballLifter.setPosition(0.2);
        rechargeTime = 0;
        runTimes -= 1;
      }
    }

    while (autoShooting = true) {
      if (runTimes <= 0) {
        shooter.setPower(0);
        ballLifter.setPosition(0.2);
        autoShooting = false;
      }
    }
  }

  // AUTO AZUL
  private void doAutoBlue() {
    runningAuto = true;
    // AUTO AQUI
    telemetry.addLine("Você está rodando o autonômo azul.");
    telemetry.update();
    ShootAuto(3); // Lança 3 bolas.
    TeleOp();
    // FIM DO AUTO.
    runningAuto = false;
  }

  // AUTO VERMELHO
  public void doAutoRed() {
    runningAuto = true;
    // AUTO AQUI.
    telemetry.addLine("Você está rodando o autonômo vermelho.");
    telemetry.update();
    ShootAuto(3); // Lança 3 bolas.
    TeleOp();
    // FIM DO AUTO.
    runningAuto = false;
  }
}
