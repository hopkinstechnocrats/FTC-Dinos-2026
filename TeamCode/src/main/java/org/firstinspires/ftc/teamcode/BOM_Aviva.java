/* Copyright (c) 2017 FIRST. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted (subject to the limitations in the disclaimer below) provided that
 * the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or
 * other materials provided with the distribution.
 *
 * Neither the name of FIRST nor the names of its contributors may be used to endorse or
 * promote products derived from this software without specific prior written permission.
 *
 * NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
 * LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.hardware.Servo;

/*
 * Basic Teleop for a two wheeled robot: POV (arcade) drive on the left and right sticks.
 *
 * The drive hardware itself lives in DriveTrain, which is shared with AOM_Aviva. That guarantees
 * teleop and auto use the same motor names and the same left/right direction convention, so a
 * direction fix only ever has to be made in one place.
 *
 * Remove or comment out the @Disabled line to add this OpMode to the Driver Station OpMode list
 */

@TeleOp(name = "BOM_Aviva", group = "Aviva")
//@Disabled
public class BOM_Aviva extends LinearOpMode {

    // Declare OpMode members.
    private final ElapsedTime runtime = new ElapsedTime();
    private DriveTrain driveTrain;

    // 1. Declare the Servo object
    private Servo FlowerPicker;
    private Servo Feed;

    @Override
    public void runOpMode() {
        // Looks up the drive motors and applies the shared direction convention.
        driveTrain = new DriveTrain(this);

        // 2. Map the servo to the hardware configuration name (e.g., "test_servo")
        FlowerPicker = hardwareMap.get(Servo.class, "FlowerPicker");
        Feed = hardwareMap.get(Servo.class, "Feed");

        // 3. Optional: Set an initial fallback or starting position (0.5 is center)
        FlowerPicker.setPosition(0.5);
        Feed.setPosition(0.5);

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        // Wait for the game to start (driver presses START)
        waitForStart();
        runtime.reset();

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {

            // 4. Control positions using Gamepad 1 buttons
            // Servo ranges are fractional values strictly between 0.0 and 1.0
            if (gamepad1.dpad_up) {
                // Move to minimum position (typically 0 degrees)
               FlowerPicker.setPosition(0.55);
            }
            else if (gamepad1.dpad_down) {
                // Move to center position (typically 90 degrees)
                FlowerPicker.setPosition(0.167);
            }

            if (gamepad1.a) {
                Feed.setPosition(1.0);
            } else if (gamepad1.x) {
                Feed.setPosition(0.0);
            } else {
                Feed.setPosition(0.5);
            }

            double launch = 1180; //Ticks per second

            //double launch = 0.6; // magic number
            if (gamepad1.right_trigger>0.1)
            {
                launch = (gamepad1.right_trigger * 200) + 1100; // ticks per second
               // launch = gamepad1.right_trigger * 0.7; // Manual setpoint
            }

            //double launch = gamepad1.right_trigger;
            double intake = 1.0;
            if (gamepad1.left_bumper)
            {
                intake = -1; // reverse
            }
            driveTrain.SetMechTechSpeed (launch,intake);


            // Choose to drive using either Tank Mode, or POV Mode
            // Comment out the method that's not used.  The default below is POV.

            // POV Mode uses left stick to go forward, and right stick to turn.
            // - This uses basic math to combine motions and is easier to drive straight.
            double drive = -gamepad1.left_stick_y;
            double turn  =  gamepad1.right_stick_x;
            driveTrain.driveArcade(drive, turn);

            // Tank Mode uses one stick to control each wheel.
            // - This requires no math, but it is hard to drive forward slowly and keep straight.
            // driveTrain.tankDrive(-gamepad1.left_stick_y, -gamepad1.right_stick_y);

            // Show the elapsed game time and wheel power.
            telemetry.addData("Status", "Run Time: %s", runtime);
            telemetry.addData("Motors", "left (%.2f), right (%.2f)", driveTrain.getLeftPower(), driveTrain.getRightPower());
            telemetry.addData("Mech", "launch (%.2f), intake  (%.2f)", launch, intake);
            telemetry.addData("Vel", "launch (%.2f) ticks per second", driveTrain.GetLaunchSpeed());
            telemetry.update();
        }

        // Driver pressed STOP: make sure the wheels are powered off before the OpMode exits.
        driveTrain.stop();
    }
}
