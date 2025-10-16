package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name = "codigoFuncional0710")
public class codigoAtual extends LinearOpMode {

   private DcMotor shooter;
   private CRServo servo;
   private DcMotor frontRight;
   private DcMotor backRight;
   private DcMotor frontLeft;
   private DcMotor backLeft;
   private DcMotor chargeSystem1;

   /**
    * Describe this function...
    */
   private void SHOOTER() {
      if (gamepad1.dpad_left) {
         shooter.setPower(-1);

      } else if (gamepad1.dpad_right) {
         shooter.setPower(1);

      } else if (gamepad1.dpad_up) {
         shooter.setPower(0.5);
      } else {
         shooter.setPower(0);
      }
   }

   /**
    * This sample contains the bare minimum Blocks for any regular OpMode. The 3 blue
    * Comment Blocks show where to place Initialization code (runs once, after touching the
    * DS INIT button, and before touching the DS Start arrow), Run code (runs once, after
    * touching Start), and Loop code (runs repeatedly while the OpMode is active, namely not
    * Stopped).
    */
   @Override
   public void runOpMode() {
      shooter = hardwareMap.get(DcMotor.class, "shooter");
      servo = hardwareMap.get(CRServo.class, "servo");
      frontRight = hardwareMap.get(DcMotor.class, "frontRight");
      backRight = hardwareMap.get(DcMotor.class, "backRight");
      frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
      backLeft = hardwareMap.get(DcMotor.class, "backLeft");
      chargeSystem1 = hardwareMap.get(DcMotor.class, "chargeSystem1");

      // Put initialization blocks here.
      INITAL_SETUP();
      waitForStart();
      if (opModeIsActive()) {
         // Put run blocks here.
         while (opModeIsActive()) {
            INTAKE();
            MECANUM_DRIVE();
            SHOOTER();
            telemetry.update();
         }
      }
   }

   /**
    * Describe this function...
    */
   private void INTAKE() {
      if (gamepad1.x) {
         servo.setPower(-1);

      } else if (gamepad1.b) {
         servo.setPower(1);

      } else {
         servo.setPower(0);
      }
   }

   /**
    * Describe this function...
    */
   private void INITAL_SETUP() {
      frontRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
      frontRight.setDirection(DcMotor.Direction.REVERSE);
      backRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
      backRight.setDirection(DcMotor.Direction.REVERSE);
      frontLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
      frontLeft.setDirection(DcMotor.Direction.REVERSE);
      backLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
      backLeft.setDirection(DcMotor.Direction.FORWARD);
      servo.setDirection(CRServo.Direction.REVERSE);
      chargeSystem1.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
      chargeSystem1.setDirection(DcMotor.Direction.FORWARD);
      shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
      shooter.setDirection(DcMotor.Direction.FORWARD);
   }

   /**
    * Describe this function...
    */
   private void MECANUM_DRIVE() {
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

   private void TELEMETRY() {
      telemetry.addData("Shooter Velocity", shooter.getPower());
      telemetry.update();
   }

}
