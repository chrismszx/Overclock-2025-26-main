package org.firstinspires.ftc.teamcode.opModes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.JavaUtil;
import org.firstinspires.ftc.robotcore.external.hardware.camera.BuiltinCameraDirection;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.MatOfPoint;
import org.opencv.core.MatOfPoint2f;
import org.opencv.core.Point;
import org.opencv.core.Scalar;
import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;
import org.openftc.easyopencv.OpenCvCamera;
import org.openftc.easyopencv.OpenCvCameraFactory;
import org.openftc.easyopencv.OpenCvCameraRotation;
import org.openftc.easyopencv.OpenCvPipeline;
import org.openftc.easyopencv.OpenCvWebcam;

import java.util.*;
@TeleOp(name = "main1510")
public class main1510 extends LinearOpMode {

  private BallPipeline ballPipeline;
  private DcMotor shooter;
  private CRServo servoIntake;
  private Servo servoLifter;
  private DcMotor frontRight;
  private DcMotor backRight;
  private DcMotor frontLeft;
  private DcMotor backLeft;
  private DcMotor chargeSystem1;
  private WebcamName aprilTagWebcam;
  private WebcamName openCvWebcam;
  private OpenCvWebcam openCvWebcamObject;
  private String operationSelected = "TELEOP";
  private static final int shotVelocity = 1300;
  boolean runningAuto = false;
  boolean teleOpRunning = false;
  boolean autoSelectionStarted = false;
  boolean buttonPressed = false;
  boolean auto = false;
  boolean autoFullyCharged = false;

  boolean hasItStarted = false;
  float launchSpeed = 1;
  double pressTime = 0;
  double rechargeTime = 0;
  double motorPower = 1;
  final double UP = 0.5;
  final double DOWN = 0.25;
  public final int WIDTH = 640;
  public final int HEIGHT = 480;

  String team = "";
  List<AprilTagDetection> myAprilTagDetections;
  AprilTagDetection myAprilTagDetection;
  AprilTagProcessor myAprilTagProcessor;
  private VisionPortal visionPortal;

  @Override
  public void runOpMode() {
    shooter = hardwareMap.get(DcMotor.class, "shooter");
    servoIntake = hardwareMap.get(CRServo.class, "servoIntake");
    frontRight = hardwareMap.get(DcMotor.class, "frontRight");
    backRight = hardwareMap.get(DcMotor.class, "backRight");
    frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
    backLeft = hardwareMap.get(DcMotor.class, "backLeft");
    chargeSystem1 = hardwareMap.get(DcMotor.class, "chargeSystem1");
    servoLifter = hardwareMap.get(Servo.class, "servoLifter");
    aprilTagWebcam = hardwareMap.get(WebcamName.class, "Webcam 1");
    openCvWebcam = hardwareMap.get(WebcamName.class, "Webcam 2");
    InitalSetup();
    InitAprilTag();
    InitBallPipeline();

    while (!isStarted() && !isStopRequested()) {
      teamSelection();
      if (!team.isEmpty()) {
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
  private void InitalSetup() {
    frontRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    frontRight.setDirection(DcMotor.Direction.REVERSE);
    backRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    backRight.setDirection(DcMotor.Direction.REVERSE);
    frontLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    frontLeft.setDirection(DcMotor.Direction.REVERSE);
    backLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    backLeft.setDirection(DcMotor.Direction.FORWARD);
    servoIntake.setDirection(CRServo.Direction.REVERSE);
    servoLifter.setDirection(Servo.Direction.FORWARD);
    chargeSystem1.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    chargeSystem1.setDirection(DcMotor.Direction.FORWARD);
    shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    shooter.setDirection(DcMotor.Direction.FORWARD);
  }

  private void teamSelection() {
    if (team.isEmpty()) {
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

  private void TeleOp() {
    teleOpRunning = true;
    while (teleOpRunning && opModeIsActive()) {
      Intake();
      MecanumDrive();
      Shooter();
      BallLift();
      BallAlign();
      MacroAlign();
    }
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

  private void Intake() {
    if (!gamepad2.x) {
      if (gamepad2.a) {
        servoIntake.setPower(1);
      } else if (gamepad2.y) {
        servoIntake.setPower(-1);
      } else {
        servoIntake.setPower(0);
      }
    }
  }

  public final void BallLift() {
    // NÃO MODOFICAR OS VALORES NESTA ÁREA, RISCO DE QUEBRA DA ALAVANCA
    if (gamepad2.dpad_right) {
      servoLifter.setPosition(UP);
    } else if (gamepad2.dpad_left) {
      servoLifter.setPosition(DOWN);
    } else if(!buttonPressed) {
      servoLifter.setPosition(DOWN);
    }
  }

  private void Shooter() {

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
        servoLifter.setPosition(UP);
        rechargeTime = getRuntime();
      }

      if (rechargeTime != 0) {
        double sinceRechargeTime = getRuntime() - rechargeTime;

        if (sinceRechargeTime >= 0.5 && sinceRechargeTime <= 3) {
          servoIntake.setPower(1);
          servoLifter.setPosition(DOWN);
        } else if (sinceRechargeTime > 1.5) {
          servoIntake.setPower(0);
          servoLifter.setPosition(DOWN);
          rechargeTime = 0;
        } else {
          servoIntake.setPower(0);
        }
      } else {
        servoIntake.setPower(0);
      }
    } else {
      shooter.setPower(0);
      pressTime = 0;
      buttonPressed = false;
      rechargeTime = 0;
    }
  }


  private void InitAprilTag() {
    AprilTagProcessor.Builder myAprilTagProcessorBuilder = new AprilTagProcessor.Builder();
    boolean USE_WEBCAM = true;
    VisionPortal.Builder myVisionPortalBuilder = new VisionPortal.Builder();
    myAprilTagProcessor = myAprilTagProcessorBuilder.build();

    if (USE_WEBCAM) {
      myVisionPortalBuilder.setCamera(aprilTagWebcam);
    } else {
      myVisionPortalBuilder.setCamera(BuiltinCameraDirection.BACK);
    }
    myVisionPortalBuilder.addProcessor(myAprilTagProcessor);
    myVisionPortalBuilder.enableLiveView(false);
    visionPortal = myVisionPortalBuilder.build();
  }

  private void InitBallPipeline() {

    int cameraMonitorViewId = hardwareMap.appContext.getResources().getIdentifier("cameraMonitorViewId", "id", hardwareMap.appContext.getPackageName());
    openCvWebcamObject = OpenCvCameraFactory.getInstance().createWebcam(openCvWebcam, cameraMonitorViewId);

    ballPipeline = new BallPipeline();
    openCvWebcamObject.setPipeline(ballPipeline);

    openCvWebcamObject.openCameraDeviceAsync(new OpenCvCamera.AsyncCameraOpenListener() {
      @Override
      public void onOpened() {
        openCvWebcamObject.startStreaming(WIDTH, HEIGHT, OpenCvCameraRotation.UPRIGHT);
      }

      @Override
      public void onError(int errorCode) {
        telemetry.addData("Camera Error", "Code: " + errorCode);
        telemetry.update();
      }
    });

  }

  public void BallAlign() {

    if (ballPipeline.isBallVisible()) {
      telemetry.addLine("Ball Visible");
      Point ballCenter = ballPipeline.getBallCenter();
      float ballRadius = ballPipeline.getBallRadius();
      double area = ballPipeline.getArea();

      final Point center = new Point(WIDTH/2, HEIGHT/2);

      telemetry.addData("BallCenterX: ", ballCenter.x);
      telemetry.addData("BallCenterY: ", ballCenter.y);
      telemetry.addData("BallRadius: ", ballRadius);

      if (gamepad1.a) {
        if (ballCenter.x < center.x && center.x - ballCenter.x > 40) {
          turn(-0.3);
        } else if (ballCenter.x > center.x && center.x - ballCenter.x < 40) {
          turn(0.3);
        }


        if (area > 500 && area < 2500) {
          forward(0.3);
        }
      }
    }
  }

  private void MacroAlign() {
    myAprilTagDetections = myAprilTagProcessor.getDetections();
    if (gamepad2.left_bumper && myAprilTagDetections != null) {
      if (myAprilTagDetection.metadata != null && team.equals("blue")) {
        if (myAprilTagDetection.id == 20) {
          if (myAprilTagDetection.ftcPose.x > 100) {
            turn(-0.3);
          } else if (myAprilTagDetection.ftcPose.x < 0) {
            turn(0.3);
          }
        }
      } else if (myAprilTagDetection.metadata != null && team.equals("red")) {
        if (myAprilTagDetection.id == 24) {
          if (myAprilTagDetection.ftcPose.x > 100) {
            turn(0.3);
          } else if (myAprilTagDetection.ftcPose.x < 0) {
            turn(-0.3);
          }
        }
      } else {
        stopTheMotors();
      }
    }
  }

  private void Auto() throws InterruptedException {
    if(!team.isEmpty() && !autoSelectionStarted) {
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

  public void BallAlignAuto() {
    while (ballPipeline.isBallVisible()) {
      Point ballCenter = ballPipeline.getBallCenter();
      float ballRadius = ballPipeline.getBallRadius();
      double area = ballPipeline.getArea();
      int ballsCaptured = 0;

      final Point center = new Point(WIDTH/2, HEIGHT/2);

      if (ballCenter.x < center.x && center.x - ballCenter.x > 40) {
        turn(-0.3);
      } else if (ballCenter.x > center.x && center.x - ballCenter.x < 40) {
        turn(0.3);
      }

      if (area > 500 && area < 2500) {
        forward(0.3);
      } else if(area > 2500) {
        intake(1);
        ballsCaptured++;
      }

      if(ballsCaptured == 3) {
        autoFullyCharged = true;
      }
    }
  }

  private void AutoMacroAlign() {
    myAprilTagDetections = myAprilTagProcessor.getDetections();
    if (myAprilTagDetections != null && myAprilTagDetection.metadata != null) {
      if (myAprilTagDetection.ftcPose.x > 100) {
        turn(-0.3);
      } else if (myAprilTagDetection.ftcPose.x < 0) {
        turn(0.3);
      }

      if (myAprilTagDetection.ftcPose.y > 100 && myAprilTagDetection.ftcPose.x > 0 && myAprilTagDetection.ftcPose.x < 5) {
        forward(1);
      }
    } else {
      turn(0.3);
    }
  }

  private void ShootAuto(int runTimes) {
    double autoShootTime = getRuntime();
    double rechargeTime = 0;
    boolean autoShooting = true;
    shooter.setPower(1);

    while (runTimes > 0) {
      if (getRuntime() - autoShootTime >= 2) {
        servoLifter.setPosition(0.5);
        rechargeTime = getRuntime();
      } else if (getRuntime() - rechargeTime >= 0.5) {
        servoLifter.setPosition(0.2);
        rechargeTime = 0;
        runTimes -= 1;
      }
    }

    while (autoShooting = true) {
      if (runTimes <= 0) {
        shooter.setPower(0);
        servoLifter.setPosition(0.2);
        autoShooting = false;
      }
    }
  }

  private void forward(double power) {
    backLeft.setPower(power);
    frontLeft.setPower(power);
    backRight.setPower(power);
    frontRight.setPower(power);
  }

  private void turn(double power) {
    backRight.setPower(-power);
    frontRight.setPower(-power);
    frontLeft.setPower(power);
    frontLeft.setPower(power);
  }

  private void strafe(double power) {
    backRight.setPower(-power);
    frontRight.setPower(power);
    frontLeft.setPower(-power);
    frontLeft.setPower(power);
  }

  private void intake(double power) {
    servoIntake.setPower(power);
  }

  private void stopTheMotors() {
    backRight.setPower(0);
    frontRight.setPower(0);
    frontLeft.setPower(0);
    frontLeft.setPower(0);
  }

  // AUTO AZUL
  private void doAutoBlue() {
    runningAuto = true;
    // AUTO AQUI
    telemetry.addLine("Você está rodando o autonômo azul.");
    telemetry.update();

    forward(0.3);
    sleep(2300);
    stopTheMotors();
    turn(-0.3);
    sleep(220);
    stopTheMotors();
    ShootAuto(3); // Lança 3 bolas.
    sleep(6000);
    turn(-0.3);
    sleep(660);
    stopTheMotors();
    BallAlignAuto();
    if (autoFullyCharged) {
      turn(0.3);
      sleep(660);
      while (myAprilTagDetection == null || myAprilTagDetection.ftcPose.y > 100) {
        AutoMacroAlign();
      }
      ShootAuto(3);
      sleep(200); // ESTE VALOR DEVERÁ SER O TEMPO RESTANTE ATÉ O FIM DO PERÍODO DE AUTÔNOMO E COMEÇO DO TELEOP
    }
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

  // TELEMETRIA
  // ATUALMENTE -> DADOS DOS MOTORES E REFERENCIAL POR APRILTAGS
  // OBJETIVO -> VALORES DE ODOMETRIA TAMBÉM
  public void Telemetry() {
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
}

class BallPipeline extends OpenCvPipeline {
  private volatile boolean isBallVisible = false;
  private volatile Point ballCenter = new Point(0,0);
  private volatile float ballRadius = 0f;
  double maxArea = 0;
  public static final Scalar greenBallLowerB = new Scalar(30,150,100);
  public static final Scalar greenBallUpperB = new Scalar(90,255,255);
  public boolean isBallVisible() { return isBallVisible; }
  public Point getBallCenter() { return ballCenter; }
  public float getBallRadius() { return ballRadius; }
  public double getArea() { return maxArea; }

  @Override
  public Mat processFrame(Mat input) {

    Mat hsv = new Mat();
    Mat rgb2hsv = new Mat();
    Mat mask = new Mat();
    Mat hierarchy = new Mat();


    Imgproc.cvtColor(input, rgb2hsv, Imgproc.COLOR_RGBA2RGB);
    Imgproc.cvtColor(rgb2hsv, hsv, Imgproc.COLOR_RGB2HSV);

    Core.inRange(hsv, greenBallLowerB, greenBallUpperB, mask);
    Imgproc.GaussianBlur(mask, mask, new Size(5,5), 0);

    List<MatOfPoint> contours = new ArrayList<>();

    Imgproc.findContours(mask, contours, hierarchy, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE);

    maxArea = 0;
    MatOfPoint largestContour = null;

    for (MatOfPoint contour : contours) {
      double area = Imgproc.contourArea(contour);
      if (area > maxArea) {
        maxArea = area;
        largestContour = contour;
      }
    }

    // NESSA PARTE -> AJUSTAR TAMANHO MÍNIMO DE AREA, POR EXEMPLO
    if (largestContour != null && maxArea > 2500) {
      Imgproc.drawContours(input, List.of(largestContour), -1, new Scalar(0,255,0),3);

      MatOfPoint2f largestContourLocal = new MatOfPoint2f(largestContour.toArray());
      Point center = new Point();
      float[] radius = new float[1];
      Imgproc.minEnclosingCircle(largestContourLocal, center, radius);
      largestContourLocal.release();

      ballCenter = center;
      ballRadius = radius[0];
      isBallVisible = true;

      Imgproc.circle(input, center, (int) radius[0], new Scalar(0, 255, 0), 2);
      Imgproc.circle(input, center, 3, new Scalar(0, 255, 0), -1);
    } else {
      isBallVisible = false;
      ballRadius = 0;
    }

    hsv.release();
    hierarchy.release();
    for (MatOfPoint c : contours) {
      c.release();
    }

    return input;
  }
}