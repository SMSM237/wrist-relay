package com.smsm.wristrelay.watch;

import static org.junit.Assert.assertArrayEquals;
import org.junit.Test;

public final class WatchAlertsTest {
    @Test public void strongModeHasTwoBoundedPulsesAtMaximumRequestedAmplitude() {
        assertArrayEquals(new long[]{0, 320, 120, 380}, WatchAlerts.pattern());
        assertArrayEquals(new int[]{0, 255, 0, 255}, WatchAlerts.amplitudes());
    }
}
