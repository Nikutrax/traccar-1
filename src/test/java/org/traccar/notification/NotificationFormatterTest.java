package org.traccar.notification;

import org.junit.jupiter.api.Test;
import org.traccar.model.Event;
import org.traccar.model.Position;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class NotificationFormatterTest {

    @Test
    public void testBatteryAlarmDetails() {
        var event = new Event(Event.TYPE_ALARM, 1);
        event.set(Position.KEY_ALARM, Position.ALARM_LOW_BATTERY);
        var position = new Position();
        position.set(Position.KEY_BATTERY_LEVEL, 0);
        position.set(Position.KEY_BATTERY, 3.2);
        position.set(Position.KEY_POWER, 12.0);

        assertEquals(" (0%, 3.2 V)", NotificationFormatter.formatAlarmDetails(event, position));

        position.removeAttribute(Position.KEY_BATTERY_LEVEL);
        assertEquals(" (3.2 V)", NotificationFormatter.formatAlarmDetails(event, position));

        position.removeAttribute(Position.KEY_BATTERY);
        assertEquals("", NotificationFormatter.formatAlarmDetails(event, position));
    }

    @Test
    public void testPowerAlarmDetails() {
        var event = new Event(Event.TYPE_ALARM, 1);
        event.set(Position.KEY_ALARM, Position.ALARM_LOW_POWER);
        var position = new Position();
        position.set(Position.KEY_POWER, 11.2);
        position.set(Position.KEY_BATTERY_LEVEL, 15);

        assertEquals(" (11.2 V)", NotificationFormatter.formatAlarmDetails(event, position));
        assertEquals("", NotificationFormatter.formatAlarmDetails(event, null));

        event.set(Position.KEY_ALARM, Position.ALARM_SOS);
        assertEquals("", NotificationFormatter.formatAlarmDetails(event, position));
    }

}
