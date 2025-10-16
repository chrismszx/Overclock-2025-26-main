@Autonomous
public class Decode_RedAutoV1 extends LinearOpMode {

    private DcMotor backLeft;
    private DcMotor backRight;
    private DcMotor frontLeft;
    private DcMotor frontRight;
    private DcMotor flywheel;
    private CRServo servo;
    private DcMotor coreHex;

    private static final int shotVelocity = 1300;
    private ElapsedTime autoLaunchTimer = new ElapsedTime();
    private ElapsedTime autoDriveTimer = new ElapsedTime();
    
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

    waitForStart(); // AGUARDA O SEGUNDO CLICK NO BOTÃO DE START
    
    if (opModeIsActive()) { // LOOP PRINCIPAL

    }
  }
}