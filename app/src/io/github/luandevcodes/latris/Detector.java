// Latris - toggles the flashlight with a double shake
// SPDX-License-Identifier: GPL-3.0-only
// No warranty, see the LICENSE file
//
// Based in part on the approach of Chop Torch, by santanu19911013-svg (GPLv3)
// https://github.com/santanu19911013-svg/chop-torch
// Rewritten and calibrated for the Galaxy M62

package io.github.luandevcodes.latris;

// Decides whether a movement is the "double shake" gesture
// It uses nothing from Android, so it can be tested on a PC with recorded readings
//
// How it works, following the approach of Chop Torch: in Motorola's gesture, the
// phone moves from side to side along the X axis (the short side of the screen). Each
// shake pushes X hard to one side and then to the other. Two shakes = 4 sides
// Walking mostly moves the Y and Z axes, and a circle does not alternate X as quickly
class Detector {

    static final int NOTHING = 0, GESTURE = 1, ALMOST = 2;

    // ===== Sensitivity settings =====
    static final float X_LIMIT = 28f;        // minimum force on each side, in m/s² (about 3 g)
    static final int MIN_SIDES = 4;          // left, right, left, right
    static final long MAX_PAUSE = 350_000_000L;     // 0.35 s without force ends the gesture
    static final long MAX_TIME = 650_000_000L;      // from the 1st to the 4th side, at most 0.65 s
    static final long COOLDOWN = 750_000_000L;      // minimum time between two activations

    // Force used in practice. It is X_LIMIT, unless the phone's sensor measures too little
    private float xLimit = X_LIMIT;

    private int currentSide = 0;             // +1 right, -1 left, 0 none
    private int sides = 0;
    private boolean alreadyFired = false;
    private long lastStrong = 0;
    private long lastGesture = -COOLDOWN;

    // Time at which each of the latest sides began
    private final long[] starts = new long[MIN_SIDES];

    // Data about the latest movement, for the log
    int countedSides = 0;
    float peakForce = 0;

    // Some phones have sensors with a short range, which would never reach X_LIMIT
    // For them, 80% of the range is enough
    void fitTo(float sensorRange) {
        if (sensorRange > 0) xLimit = Math.min(X_LIMIT, sensorRange * 0.8f);
    }

    // Forgets the current movement, so that the next gesture starts from scratch
    void reset() {
        sides = 0;
        currentSide = 0;
        alreadyFired = false;
        lastGesture = -COOLDOWN;
    }

    // Takes one reading (time in nanoseconds) and returns NOTHING, GESTURE or ALMOST
    int read(long time, float x) {
        int result = NOTHING;

        // The phone calmed down, so the previous movement is over
        if (sides > 0 && time - lastStrong > MAX_PAUSE) {
            countedSides = sides;
            if (!alreadyFired && sides >= MIN_SIDES - 1) result = ALMOST;
            sides = 0;
            currentSide = 0;
            alreadyFired = false;
        }

        float force = Math.abs(x);
        if (force < xLimit) return result;

        if (sides == 0) peakForce = 0;
        peakForce = Math.max(peakForce, force);
        lastStrong = time;

        int side = x > 0 ? 1 : -1;
        if (side == currentSide) return result;   // still the same side

        // The side changed: store the time, reusing the slots in the array
        currentSide = side;
        starts[sides % MIN_SIDES] = time;
        sides++;

        if (alreadyFired || sides < MIN_SIDES || time - lastGesture < COOLDOWN) return result;

        // The last 4 sides must have been quick
        long first = starts[sides % MIN_SIDES];
        if (time - first > MAX_TIME) return result;

        alreadyFired = true;   // shaking on and on does not trigger it again
        lastGesture = time;
        countedSides = sides;
        return GESTURE;
    }
}